import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/**
 * Proves/disproves whether mixin remaps annotation selectors at runtime by rewriting
 * string values inside mixin annotations of a single class in the built jar.
 *
 * Usage: PatchAnno <inJar> <outJar> <internalClassName> <oldValue> <newValue>
 */
public final class PatchAnno {
    public static void main(String[] args) throws Exception {
        Path in = Paths.get(args[0]);
        Path out = Paths.get(args[1]);
        String targetClass = args[2];
        String oldValue = args[3];
        String newValue = args[4];
        int patched = 0;
        try (ZipInputStream zis = new ZipInputStream(Files.newInputStream(in));
             ZipOutputStream zos = new ZipOutputStream(Files.newOutputStream(out))) {
            ZipEntry e;
            byte[] buf = new byte[8192];
            while ((e = zis.getNextEntry()) != null) {
                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                int n;
                while ((n = zis.read(buf)) > 0) {
                    bos.write(buf, 0, n);
                }
                byte[] data = bos.toByteArray();
                if (e.getName().equals(targetClass + ".class")) {
                    ClassReader cr = new ClassReader(data);
                    ClassNode cn = new ClassNode();
                    cr.accept(cn, 0);
                    patched += patchAnnotations(cn, oldValue, newValue);
                    ClassWriter cw = new ClassWriter(0);
                    cn.accept(cw);
                    data = cw.toByteArray();
                }
                ZipEntry ne = new ZipEntry(e.getName());
                ne.setTime(e.getTime());
                zos.putNextEntry(ne);
                zos.write(data);
                zos.closeEntry();
            }
        }
        System.out.println("patched values: " + patched);
    }

    private static int patchAnnotations(ClassNode cn, String oldValue, String newValue) {
        int count = 0;
        count += patchList(cn.visibleAnnotations, oldValue, newValue);
        count += patchList(cn.invisibleAnnotations, oldValue, newValue);
        for (MethodNode mn : cn.methods) {
            count += patchList(mn.visibleAnnotations, oldValue, newValue);
            count += patchList(mn.invisibleAnnotations, oldValue, newValue);
            if (mn.visibleParameterAnnotations != null) {
                for (List<AnnotationNode> param : mn.visibleParameterAnnotations) {
                    count += patchList(param, oldValue, newValue);
                }
            }
        }
        for (FieldNode fn : cn.fields) {
            count += patchList(fn.visibleAnnotations, oldValue, newValue);
            count += patchList(fn.invisibleAnnotations, oldValue, newValue);
        }
        return count;
    }

    private static int patchList(List<AnnotationNode> annos, String oldValue, String newValue) {
        if (annos == null) {
            return 0;
        }
        int count = 0;
        for (AnnotationNode an : annos) {
            count += patchValues(an.values, oldValue, newValue);
        }
        return count;
    }

    @SuppressWarnings("unchecked")
    private static int patchValues(List<Object> values, String oldValue, String newValue) {
        if (values == null) {
            return 0;
        }
        int count = 0;
        for (int i = 0; i < values.size(); i++) {
            Object v = values.get(i);
            if (v instanceof String) {
                if (oldValue.equals(v)) {
                    values.set(i, newValue);
                    count++;
                }
            } else if (v instanceof List) {
                List<Object> list = (List<Object>) v;
                for (int j = 0; j < list.size(); j++) {
                    Object item = list.get(j);
                    if (item instanceof String && oldValue.equals(item)) {
                        list.set(j, newValue);
                        count++;
                    } else if (item instanceof AnnotationNode) {
                        count += patchValues(((AnnotationNode) item).values, oldValue, newValue);
                    }
                }
            } else if (v instanceof AnnotationNode) {
                count += patchValues(((AnnotationNode) v).values, oldValue, newValue);
            }
        }
        return count;
    }
}
