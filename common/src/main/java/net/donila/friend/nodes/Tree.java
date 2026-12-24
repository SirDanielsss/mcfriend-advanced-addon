package net.donila.friend.nodes;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.donila.friend.task.Task;

public final class Tree {
    final String name;
    final int rank;
    final String source;
    final Tree.Sheet main;

    public static Tree.Builder builder(String name, int rank, String source) {
        return new Tree.Builder(name, rank, source);
    }

    private Tree(String name, int rank, String source, Tree.Sheet main) {
        this.name = name;
        this.rank = rank;
        this.source = source;
        this.main = main;
    }

    private record Arrow(int from, String answer, int to) {
    }

    public static final class Builder {
        private final String name;
        private final int rank;
        private final String source;
        private final Map<String, Tree.Sheet> sheets = new LinkedHashMap<>();

        private Builder(String name, int rank, String source) {
            this.name = name;
            this.rank = rank;
            this.source = source;
        }

        public Tree.Sheet sheet(String name) {
            Tree.Sheet sheet = new Tree.Sheet(name);
            if (this.sheets.putIfAbsent(name, sheet) != null) {
                throw new IllegalStateException("дело «" + this.name + "»: лист «" + name + "» записан дважды");
            } else {
                return sheet;
            }
        }

        public Task build() {
            if (this.sheets.isEmpty()) {
                throw new IllegalStateException("дело «" + this.name + "»: ни одного листа");
            }

            for (Tree.Sheet sheet : this.sheets.values()) {
                for (Tree.Arrow arrow : sheet.arrows) {
                    Tree.Node from = sheet.nodes.get(arrow.from());
                    Tree.Node to = sheet.nodes.get(arrow.to());
                    if (from == null || to == null) {
                        throw new IllegalStateException("лист «" + sheet.name + "»: стрелка " + arrow.from() + " → " + arrow.to() + " ведёт мимо нод");
                    }

                    if (from.on.putIfAbsent(arrow.answer(), to) != null) {
                        throw new IllegalStateException(from.where() + ": две стрелки «" + arrow.answer() + "»");
                    }
                }

                for (Tree.Node node : sheet.nodes.values()) {
                    if (node.kind == Tree.Kind.CALL) {
                        node.target = this.sheets.get(node.call);
                        if (node.target == null) {
                            throw new IllegalStateException(node.where() + ": зовёт лист «" + node.call + "», а его нет");
                        }
                    }

                    boolean ends = node.kind == Tree.Kind.END || node.kind == Tree.Kind.ANSWER;
                    if (ends != node.on.isEmpty()) {
                        throw new IllegalStateException(node.where() + (ends ? ": из конца выходит стрелка" : ": из ноды никуда не идёт"));
                    }
                }
            }

            Tree.Sheet main = this.sheets.values().iterator().next();
            if (main.start != null && main.start.kind == Tree.Kind.TASK) {
                return new TreeTask(new Tree(this.name, this.rank, this.source, main));
            } else {
                throw new IllegalStateException("дело «" + this.name + "»: главный лист начинается не с «дело»");
            }
        }
    }

    enum Kind {
        TASK,
        TAKE,
        ASK,
        ACT,
        END,
        ANSWER,
        CALL;
    }

    static final class Node {
        final Tree.Sheet sheet;
        final int id;
        final String text;
        final Tree.Kind kind;
        Question question;
        Action action;
        String answer;
        String call;
        Tree.Sheet target;
        final Map<String, Tree.Node> on = new LinkedHashMap<>();

        Node(Tree.Sheet sheet, int id, String text, Tree.Kind kind) {
            this.sheet = sheet;
            this.id = id;
            this.text = text;
            this.kind = kind;
        }

        String where() {
            return "лист «" + this.sheet.name + "», нода " + this.id + " («" + this.text + "»)";
        }
    }

    public static final class Sheet {
        final String name;
        final Map<Integer, Tree.Node> nodes = new LinkedHashMap<>();
        private final List<Tree.Arrow> arrows = new ArrayList<>();
        Tree.Node start;

        private Sheet(String name) {
            this.name = name;
        }

        private Tree.Node add(int id, String text, Tree.Kind kind) {
            Tree.Node node = new Tree.Node(this, id, text, kind);
            if (this.nodes.putIfAbsent(id, node) != null) {
                throw new IllegalStateException("лист «" + this.name + "»: нода " + id + " записана дважды");
            }

            if (this.start == null) {
                this.start = node;
            }

            return node;
        }

        public void task(int id, String text) {
            this.add(id, text, Tree.Kind.TASK);
        }

        public void take(int id, String text) {
            this.add(id, text, Tree.Kind.TAKE);
        }

        public void ask(int id, String text, Question question) {
            this.add(id, text, Tree.Kind.ASK).question = question;
        }

        public void act(int id, String text, Action action) {
            this.add(id, text, Tree.Kind.ACT).action = action;
        }

        public void end(int id, String text) {
            this.add(id, text, Tree.Kind.END);
        }

        public void answer(int id, String text, String answer) {
            this.add(id, text, Tree.Kind.ANSWER).answer = answer;
        }

        public void call(int id, String text, String sheet) {
            this.add(id, text, Tree.Kind.CALL).call = sheet;
        }

        public void arrow(int from, int to) {
            this.arrows.add(new Tree.Arrow(from, "", to));
        }

        public void arrow(int from, String answer, int to) {
            this.arrows.add(new Tree.Arrow(from, answer, to));
        }
    }
}
