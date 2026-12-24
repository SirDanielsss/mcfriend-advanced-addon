import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.Remapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

/**
 * Remaps compiled classes from yarn names to the MCP names ForgeGradle compiles
 * 1.16.5 against.
 *
 * ForgeGradle 5 for 1.16.5 links against MCP names (net.minecraft.util.ResourceLocation,
 * getPath, ...), not Mojang official ones, so the shared code has to be remapped to MCP:
 *
 *   obf --(intermediary.tiny)--> intermediary --(yarn.tiny)--> named
 *   obf --(output.srg: obf->SRG)--> SRG --(output.tsrg: MCP->SRG)--> MCP
 *
 * Usage: MappingTool <intermediary.tiny> <yarn.tiny> <obf2srg> <mcp2srg>
 *                    <inClasses> <outClasses> [dump.tiny]
 */
public final class MappingTool {

    static final class Tiny {
        String[] namespaces;
        final Map<String, String[]> classes = new LinkedHashMap<>();
        final Map<String, String[]> members = new LinkedHashMap<>();

        int indexOf(String ns) {
            for (int i = 0; i < namespaces.length; i++) {
                if (namespaces[i].equals(ns)) {
                    return i;
                }
            }
            return -1;
        }
    }

    public static void main(String[] args) throws Exception {
        Path intermediaryPath = Paths.get(args[0]);
        Path yarnPath = Paths.get(args[1]);
        Path srgPath = Paths.get(args[2]);
        Path mcpPath = Paths.get(args[3]);
        Path inDir = Paths.get(args[4]);
        Path outDir = Paths.get(args[5]);

        Tiny inter = readTiny(intermediaryPath);
        Tiny yarn = readTiny(yarnPath);
        int obfNs = inter.indexOf("official");
        int interNs = inter.indexOf("intermediary");
        int yarnInterNs = yarn.indexOf("intermediary");
        int namedNs = yarn.indexOf("named");
        System.out.println("intermediary ns=" + String.join("/", inter.namespaces)
                + ", yarn ns=" + String.join("/", yarn.namespaces));

        Map<String, String> obfToInter = new HashMap<>();
        Map<String, String> interToNamed = new HashMap<>();
        for (String[] value : inter.classes.values()) {
            obfToInter.put(value[obfNs], value[interNs]);
        }
        for (String[] value : yarn.classes.values()) {
            interToNamed.put(value[yarnInterNs], value[namedNs]);
        }

        // obf -> SRG (output.srg, tsrg v1: "obf srg" + indented members)
        Map<String, String> obfToSrg = new HashMap<>();
        Map<String, String> obfMembersSrg = new HashMap<>(); // obfClass|obfName -> srgName
        readObfToSrg(srgPath, obfToSrg, obfMembersSrg);

        // MCP -> SRG (output.tsrg, tsrg2: "mcp srg" + indented "mcpName [desc] srgName")
        Map<String, String> srgToMcp = new HashMap<>();
        Map<String, String> srgMembersMcp = new HashMap<>(); // srgClass|srgName -> mcpName
        readMcpToSrg(mcpPath, srgToMcp, srgMembersMcp);
        System.out.println("obf->SRG classes: " + obfToSrg.size()
                + ", MCP->SRG classes: " + srgToMcp.size());

        Map<String, String> namedToMcp = new HashMap<>();
        for (Map.Entry<String, String> e : obfToInter.entrySet()) {
            String named = interToNamed.get(e.getValue());
            String mcp = srgToMcp.get(obfToSrg.get(e.getKey()));
            if (named != null && mcp != null) {
                namedToMcp.put(named, mcp);
            }
        }
        System.out.println("joined classes: " + namedToMcp.size());

        // intermediary member lookup: interClass|interName|interDesc -> namedName
        Map<String, String> yarnMembers = new HashMap<>();
        for (Map.Entry<String, String[]> e : yarn.members.entrySet()) {
            String[] p = e.getKey().split("\\|", 3);
            String[] names = e.getValue();
            yarnMembers.put(p[0] + "|" + names[yarnInterNs] + "|" + p[2], names[namedNs]);
        }

        Map<String, String> methodMap = new HashMap<>();
        Map<String, String> fieldMap = new HashMap<>();
        Map<String, Map<String, String>> refmap = new LinkedHashMap<>();
        // yarn class -> SRG class, and yarn member -> SRG member, for the Mixin AP.
        Map<String, String> namedToSrgClass = new HashMap<>();
        Map<String, Map<String, String>> namedMembersSrg = new LinkedHashMap<>();
        // yarnOwner|yarnName|yarnDesc -> srgName, exact lookups for the mixin rewriter.
        Map<String, String> namedMemberSrgFull = new LinkedHashMap<>();
        int unresolved = 0;
        for (Map.Entry<String, String[]> e : inter.members.entrySet()) {
            String[] p = e.getKey().split("\\|", 3);
            String obfOwner = p[0];
            String obfDesc = p[2];
            String[] names = e.getValue();
            String obfName = names[obfNs];
            String interName = names[interNs];
            String interOwner = obfToInter.get(obfOwner);
            if (interOwner == null) {
                continue;
            }
            String srgOwner = obfToSrg.get(obfOwner);
            String memberKey = obfOwner + "|" + obfName + "|"
                    + (obfDesc.startsWith("(") ? obfDesc : "F");
            String srgName = obfMembersSrg.get(memberKey);
            if (srgOwner == null || srgName == null) {
                unresolved++;
                continue;
            }
            String mcpName = srgMembersMcp.get(srgOwner + "|" + srgName);
            if (mcpName == null) {
                unresolved++;
                continue;
            }
            String interDesc = remapDesc(obfDesc, obfToInter);
            String namedName = yarnMembers.get(interOwner + "|" + interName + "|" + interDesc);
            String namedOwner = interToNamed.get(interOwner);
            if (namedName == null || namedOwner == null) {
                continue;
            }
            String namedDesc = remapDesc(interDesc, interToNamed);
            String key = namedOwner + "|" + namedName + "|" + namedDesc;
            namedToSrgClass.put(namedOwner, srgOwner);
            namedMembersSrg.computeIfAbsent(namedOwner, k -> new LinkedHashMap<>())
                    .putIfAbsent(namedName, srgName);
            namedMemberSrgFull.putIfAbsent(key, srgName);
            if (obfDesc.startsWith("(")) {
                methodMap.put(key, mcpName);
            } else {
                fieldMap.put(key, mcpName);
            }
            // Mixin refmap: mixin annotation strings are still yarn names, while the
            // runtime resolves SRG member names. Key by both the yarn and the MCP
            // class name so either lookup path finds the member.
            String mcpOwner = namedToMcp.get(namedOwner);
            for (String ownerKey : new String[]{namedOwner, mcpOwner,
                    namedOwner == null ? null : namedOwner.replace('/', '.'),
                    mcpOwner == null ? null : mcpOwner.replace('/', '.')}) {
                if (ownerKey == null) {
                    continue;
                }
                Map<String, String> entry = refmap.computeIfAbsent(ownerKey, k -> new LinkedHashMap<>());
                entry.putIfAbsent(namedName, srgName);
                if (obfDesc.startsWith("(")) {
                    entry.putIfAbsent(namedName + namedDesc, srgName);
                }
            }
        }
        System.out.println("joined members: methods " + methodMap.size() + ", fields " + fieldMap.size()
                + ", unresolved " + unresolved);

        if (args.length > 6) {
            writeTiny(Paths.get(args[6]), namedToMcp, methodMap, fieldMap);
        }
        if (args.length > 7) {
            writeRefmap(Paths.get(args[7]), refmap);
            System.out.println("refmap classes: " + refmap.size());
        }
        if (args.length > 8) {
            writeTsrg(Paths.get(args[8]), namedToSrgClass, namedMembersSrg);
            System.out.println("tsrg classes: " + namedToSrgClass.size());
        }
        if (args.length > 9) {
            writeMembersTsv(Paths.get(args[9]), namedMemberSrgFull);
            System.out.println("member rows: " + namedMemberSrgFull.size());
        }



        // Owner-agnostic resolution walks the class hierarchy first, because a call like
        // PlayerEntity.squaredDistanceTo(DDD) is declared on Entity.
        Map<String, List<String>> hierarchy = readHierarchy(args.length > 10 ? Paths.get(args[10]) : null);
        System.out.println("hierarchy entries: " + hierarchy.size());

        // Calls through a mod class that extends an MC class keep the mod class as the
        // owner, so the mod hierarchy is needed as well as the MC one.
        Map<String, List<String>> combined = new HashMap<>(hierarchy);
        try (Stream<Path> stream = Files.walk(inDir)) {
            for (Path path : (Iterable<Path>) stream::iterator) {
                if (!path.toString().endsWith(".class")) {
                    continue;
                }
                ClassReader reader = new ClassReader(Files.readAllBytes(path));
                String name = reader.getClassName();
                List<String> parents = new ArrayList<>();
                if (reader.getSuperName() != null) {
                    parents.add(reader.getSuperName());
                }
                Collections.addAll(parents, reader.getInterfaces());
                combined.put(name, parents);
            }
        }
        System.out.println("combined hierarchy: " + combined.size());

        Remapper remapper = new Remapper() {
            @Override
            public String map(String internalName) {
                String mapped = namedToMcp.get(internalName);
                return mapped != null ? mapped : internalName;
            }

            @Override
            public String mapMethodName(String owner, String name, String descriptor) {
                String mapped = methodMap.get(owner + "|" + name + "|" + descriptor);
                // Inherited members go straight to SRG: ForgeGradle's reobf resolves members
                // by the declaring owner only, so an MCP name found through a subclass would
                // never be rewritten to the SRG name the runtime actually has.
                if (mapped == null) {
                    mapped = resolveInHierarchy(owner, name, descriptor,
                            namedMemberSrgFull, combined);
                }
                if (mapped == null) {
                    mapped = resolveInHierarchy(owner, name, descriptor, methodMap, combined);
                }
                return mapped != null ? mapped : name;
            }

            @Override
            public String mapFieldName(String owner, String name, String descriptor) {
                String mapped = fieldMap.get(owner + "|" + name + "|" + descriptor);
                if (mapped == null) {
                    mapped = resolveInHierarchy(owner, name, descriptor,
                            namedMemberSrgFull, combined);
                }
                if (mapped == null) {
                    mapped = resolveInHierarchy(owner, name, descriptor, fieldMap, combined);
                }
                return mapped != null ? mapped : name;
            }
        };

        int classes = 0;
        int copied = 0;
        Files.createDirectories(outDir);
        try (Stream<Path> stream = Files.walk(inDir)) {
            for (Path path : (Iterable<Path>) stream::iterator) {
                if (Files.isDirectory(path)) {
                    continue;
                }
                Path target = outDir.resolve(inDir.relativize(path).toString());
                Files.createDirectories(target.getParent());
                if (path.toString().endsWith(".class")) {
                    ClassReader reader = new ClassReader(Files.readAllBytes(path));
                    ClassWriter writer = new ClassWriter(0);
                    reader.accept(new ClassRemapper(writer, remapper), 0);
                    Files.write(target, writer.toByteArray());
                    classes++;
                } else {
                    Files.copy(path, target, StandardCopyOption.REPLACE_EXISTING);
                    copied++;
                }
            }
        }
        System.out.println("remapped classes: " + classes + ", copied resources: " + copied);
    }

    /** class \t parent1,parent2,... */
    static Map<String, List<String>> readHierarchy(Path path) throws IOException {
        Map<String, List<String>> out = new HashMap<>();
        if (path == null || !Files.exists(path)) {
            return out;
        }
        for (String line : Files.readAllLines(path, StandardCharsets.UTF_8)) {
            if (line.isEmpty()) {
                continue;
            }
            String[] parts = line.split("\t", 2);
            List<String> parents = new ArrayList<>();
            if (parts.length > 1 && !parts[1].isEmpty()) {
                for (String parent : parts[1].split(",")) {
                    if (!parent.isEmpty()) {
                        parents.add(parent);
                    }
                }
            }
            out.put(parts[0], parents);
        }
        return out;
    }

    /** Finds a member key on the owner or any of its supertypes. */
    static String resolveInHierarchy(String owner, String name, String descriptor,
                                     Map<String, String> table, Map<String, List<String>> hierarchy) {
        if (hierarchy.isEmpty() || owner == null) {
            return null;
        }
        List<String> queue = new ArrayList<>(hierarchy.getOrDefault(owner, Collections.emptyList()));
        Set<String> seen = new HashSet<>(queue);
        int guard = 0;
        while (!queue.isEmpty() && guard++ < 5000) {
            String current = queue.remove(0);
            if (current == null || current.isEmpty()) {
                continue;
            }
            String mapped = table.get(current + "|" + name + "|" + descriptor);
            if (mapped != null) {
                return mapped;
            }
            for (String parent : hierarchy.getOrDefault(current, Collections.emptyList())) {
                if (parent != null && !parent.isEmpty() && seen.add(parent)) {
                    queue.add(parent);
                }
            }
        }
        return null;
    }

    static int arity(String desc) {
        int open = desc.indexOf('(');
        if (open < 0) {
            return -1;
        }
        int close = desc.indexOf(')', open);
        int count = 0;
        int i = open + 1;
        while (i < close) {
            char c = desc.charAt(i);
            if (c == '[') {
                i++;
                continue;
            }
            if (c == 'L') {
                int end = desc.indexOf(';', i);
                i = end < 0 ? close : end + 1;
                count++;
                continue;
            }
            count++;
            i++;
        }
        return count;
    }

    static void readObfToSrg(Path path, Map<String, String> obfToSrg,
                             Map<String, String> members) throws IOException {
        List<String> lines = Files.readAllLines(path, StandardCharsets.UTF_8);

        // Pass 1: class map (needed to normalise descriptors below).
        String currentObf = null;
        for (String line : lines) {
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            if (line.charAt(0) != '\t' && line.charAt(0) != ' ') {
                String[] p = line.trim().split("\\s+");
                if (p.length >= 2) {
                    currentObf = p[0];
                    obfToSrg.put(currentObf, p[1]);
                }
            }
        }
        Map<String, String> srgToObf = new HashMap<>();
        for (Map.Entry<String, String> e : obfToSrg.entrySet()) {
            srgToObf.put(e.getValue(), e.getKey());
        }

        // Pass 2: members. Descriptors in this file are partly obf and partly SRG,
        // so index both spellings; the lookup key is the exact obf descriptor.
        currentObf = null;
        for (String line : lines) {
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            if (line.charAt(0) != '\t' && line.charAt(0) != ' ') {
                String[] p = line.trim().split("\\s+");
                if (p.length >= 2) {
                    currentObf = p[0];
                }
                continue;
            }
            if (currentObf == null) {
                continue;
            }
            String[] p = line.trim().split("\\s+");
            if (p.length == 2) {
                members.put(currentObf + "|" + p[0] + "|F", p[1]);
            } else if (p.length >= 3) {
                String desc = p[1];
                String srgName = p[p.length - 1];
                members.put(currentObf + "|" + p[0] + "|" + desc, srgName);
                String obfDesc = remapDesc(desc, srgToObf);
                if (!obfDesc.equals(desc)) {
                    members.putIfAbsent(currentObf + "|" + p[0] + "|" + obfDesc, srgName);
                }
            }
        }
    }

    static void readMcpToSrg(Path path, Map<String, String> srgToMcp,
                             Map<String, String> members) throws IOException {
        String currentSrg = null;
        for (String line : Files.readAllLines(path, StandardCharsets.UTF_8)) {
            if (line.isEmpty() || line.startsWith("tsrg")) {
                continue;
            }
            if (line.charAt(0) != '\t' && line.charAt(0) != ' ') {
                String[] p = line.trim().split("\\s+");
                if (p.length >= 2) {
                    srgToMcp.put(p[1], p[0]);
                    currentSrg = p[1];
                }
                continue;
            }
            if (currentSrg == null) {
                continue;
            }
            String[] p = line.trim().split("\\s+");
            if (p.length == 2) {
                members.put(currentSrg + "|" + p[1], p[0]);
            } else if (p.length >= 3) {
                // mcpName (desc) srgName
                members.put(currentSrg + "|" + p[p.length - 1], p[0]);
            }
        }
    }

    static Tiny readTiny(Path tiny) throws IOException {
        Tiny out = new Tiny();
        List<String> lines = Files.readAllLines(tiny, StandardCharsets.UTF_8);
        String[] header = lines.get(0).split("\t");
        out.namespaces = Arrays.copyOfRange(header, 3, header.length);
        String currentOwner = null;
        for (int n = 1; n < lines.size(); n++) {
            String line = lines.get(n);
            if (line.isEmpty()) {
                continue;
            }
            if (line.charAt(0) == 'c') {
                String[] p = line.split("\t");
                currentOwner = p[1];
                out.classes.put(p[1], Arrays.copyOfRange(p, 1, p.length));
            } else if (line.charAt(0) == '\t' && currentOwner != null) {
                String[] p = line.substring(1).split("\t");
                if (p.length < 3) {
                    continue;
                }
                if (!"m".equals(p[0]) && !"f".equals(p[0])) {
                    continue;
                }
                String[] names = Arrays.copyOfRange(p, 2, p.length);
                out.members.put(currentOwner + "|" + names[0] + "|" + p[1], names);
            }
        }
        return out;
    }

    static String remapDesc(String desc, Map<String, String> classMap) {
        StringBuilder out = new StringBuilder(desc.length() + 8);
        int i = 0;
        while (i < desc.length()) {
            char c = desc.charAt(i);
            if (c == 'L') {
                int end = desc.indexOf(';', i);
                if (end < 0) {
                    out.append(desc.substring(i));
                    break;
                }
                String name = desc.substring(i + 1, end);
                String mapped = classMap.get(name);
                out.append('L').append(mapped != null ? mapped : name).append(';');
                i = end + 1;
            } else {
                out.append(c);
                i++;
            }
        }
        return out.toString();
    }

    /** TSV: yarnOwner \t yarnName \t yarnDesc \t srgName. */
    static void writeMembersTsv(Path out, Map<String, String> members) throws IOException {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> e : members.entrySet()) {
            sb.append(e.getKey().replace('|', '\t')).append('\t').append(e.getValue()).append('\n');
        }
        Files.write(out, sb.toString().getBytes(StandardCharsets.UTF_8));
    }

    /** TSRG v1 (yarn -> SRG) for the Mixin annotation processor. */
    static void writeTsrg(Path out, Map<String, String> classes,
                          Map<String, Map<String, String>> members) throws IOException {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> e : classes.entrySet()) {
            sb.append(e.getKey()).append(' ').append(e.getValue()).append('\n');
            Map<String, String> map = members.get(e.getKey());
            if (map == null) {
                continue;
            }
            for (Map.Entry<String, String> m : map.entrySet()) {
                sb.append('\t').append(m.getKey()).append(' ').append(m.getValue()).append('\n');
            }
        }
        Files.write(out, sb.toString().getBytes(StandardCharsets.UTF_8));
    }

    static void writeRefmap(Path out, Map<String, Map<String, String>> refmap) throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        appendRefmapSection(sb, "  \"mappings\"", refmap, ",");
        // Forge 1.16.5 resolves mixin members in the "searge" environment, so the
        // same table has to be present under data.searge as well.
        sb.append("  \"data\": {\n    \"searge\"");
        sb.append(": ");
        appendRefmapBody(sb, refmap, "    ");
        sb.append("  }\n");
        sb.append("}\n");
        Files.write(out, sb.toString().getBytes(StandardCharsets.UTF_8));
    }

    static void appendRefmapSection(StringBuilder sb, String name,
                                    Map<String, Map<String, String>> refmap, String tail) {
        sb.append(name).append(": ");
        appendRefmapBody(sb, refmap, "  ");
        sb.append(tail).append('\n');
    }

    static void appendRefmapBody(StringBuilder sb, Map<String, Map<String, String>> refmap, String indent) {
        sb.append("{\n");
        int classIndex = 0;
        for (Map.Entry<String, Map<String, String>> e : refmap.entrySet()) {
            sb.append(indent).append("  ").append(json(e.getKey())).append(": {\n");
            int memberIndex = 0;
            int size = e.getValue().size();
            for (Map.Entry<String, String> m : e.getValue().entrySet()) {
                sb.append(indent).append("    ").append(json(m.getKey())).append(": ")
                        .append(json(m.getValue()));
                sb.append(++memberIndex < size ? ",\n" : "\n");
            }
            sb.append(indent).append("  }");
            sb.append(++classIndex < refmap.size() ? ",\n" : "\n");
        }
        sb.append(indent).append("}");
    }

    static String json(String value) {
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"':
                    sb.append("\\\"");
                    break;
                case '\\':
                    sb.append("\\\\");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                default:
                    sb.append(c);
            }
        }
        return sb.append('"').toString();
    }

    static void writeTiny(Path out, Map<String, String> classes,
                          Map<String, String> methods, Map<String, String> fields) throws IOException {
        StringBuilder sb = new StringBuilder("tiny\t2\t0\tnamed\tmcp\n");
        for (Map.Entry<String, String> e : classes.entrySet()) {
            sb.append("c\t").append(e.getKey()).append('\t').append(e.getValue()).append('\n');
        }
        for (Map.Entry<String, String> e : methods.entrySet()) {
            String[] p = e.getKey().split("\\|", 3);
            sb.append("\tm\t").append(p[2]).append('\t').append(p[1]).append('\t')
                    .append(e.getValue()).append('\n');
        }
        for (Map.Entry<String, String> e : fields.entrySet()) {
            String[] p = e.getKey().split("\\|", 3);
            sb.append("\tf\t").append(p[2]).append('\t').append(p[1]).append('\t')
                    .append(e.getValue()).append('\n');
        }
        Files.write(out, sb.toString().getBytes(StandardCharsets.UTF_8));
    }
}
