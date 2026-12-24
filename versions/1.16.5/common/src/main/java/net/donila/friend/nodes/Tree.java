/*
 * Decompiled with CFR 0.152.
 */
package net.donila.friend.nodes;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.donila.friend.nodes.Action;
import net.donila.friend.nodes.Question;
import net.donila.friend.nodes.TreeTask;
import net.donila.friend.task.Task;

public final class Tree {
    final String name;
    final int rank;
    final String source;
    final Sheet main;

    public static Builder builder(String name, int rank, String source) {
        return new Builder(name, rank, source);
    }

    private Tree(String name, int rank, String source, Sheet main) {
        this.name = name;
        this.rank = rank;
        this.source = source;
        this.main = main;
    }

    public static final class Builder {
        private final String name;
        private final int rank;
        private final String source;
        private final Map<String, Sheet> sheets = new LinkedHashMap<String, Sheet>();

        private Builder(String name, int rank, String source) {
            this.name = name;
            this.rank = rank;
            this.source = source;
        }

        public Sheet sheet(String name) {
            Sheet sheet = new Sheet(name);
            if (this.sheets.putIfAbsent(name, sheet) != null) {
                throw new IllegalStateException("дело «" + this.name + "»: лист «" + name + "» записан дважды");
            }
            return sheet;
        }

        public Task build() {
            if (this.sheets.isEmpty()) {
                throw new IllegalStateException("дело «" + this.name + "»: ни одного листа");
            }
            for (Sheet sheet : this.sheets.values()) {
                for (Arrow arrow : sheet.arrows) {
                    Node from = sheet.nodes.get(arrow.from());
                    Node to = sheet.nodes.get(arrow.to());
                    if (from == null || to == null) {
                        throw new IllegalStateException("лист «" + sheet.name + "»: стрелка " + arrow.from() + " → " + arrow.to() + " ведёт мимо нод");
                    }
                    if (from.on.putIfAbsent(arrow.answer(), to) == null) continue;
                    throw new IllegalStateException(from.where() + ": две стрелки «" + arrow.answer() + "»");
                }
                for (Node node : sheet.nodes.values()) {
                    boolean ends;
                    if (node.kind == Kind.CALL) {
                        node.target = this.sheets.get(node.call);
                        if (node.target == null) {
                            throw new IllegalStateException(node.where() + ": зовёт лист «" + node.call + "», а его нет");
                        }
                    }
                    if ((ends = node.kind == Kind.END || node.kind == Kind.ANSWER) == node.on.isEmpty()) continue;
                    throw new IllegalStateException(node.where() + (ends ? ": из конца выходит стрелка" : ": из ноды никуда не идёт"));
                }
            }
            Sheet main = this.sheets.values().iterator().next();
            if (main.start == null || main.start.kind != Kind.TASK) {
                throw new IllegalStateException("дело «" + this.name + "»: главный лист начинается не с «дело»");
            }
            return new TreeTask(new Tree(this.name, this.rank, this.source, main));
        }
    }

    public static final class Sheet {
        final String name;
        final Map<Integer, Node> nodes = new LinkedHashMap<Integer, Node>();
        private final List<Arrow> arrows = new ArrayList<Arrow>();
        Node start;

        private Sheet(String name) {
            this.name = name;
        }

        private Node add(int id, String text, Kind kind) {
            Node node = new Node(this, id, text, kind);
            if (this.nodes.putIfAbsent(id, node) != null) {
                throw new IllegalStateException("лист «" + this.name + "»: нода " + id + " записана дважды");
            }
            if (this.start == null) {
                this.start = node;
            }
            return node;
        }

        public void task(int id, String text) {
            this.add(id, text, Kind.TASK);
        }

        public void take(int id, String text) {
            this.add(id, text, Kind.TAKE);
        }

        public void ask(int id, String text, Question question) {
            this.add((int)id, (String)text, (Kind)Kind.ASK).question = question;
        }

        public void act(int id, String text, Action action) {
            this.add((int)id, (String)text, (Kind)Kind.ACT).action = action;
        }

        public void end(int id, String text) {
            this.add(id, text, Kind.END);
        }

        public void answer(int id, String text, String answer) {
            this.add((int)id, (String)text, (Kind)Kind.ANSWER).answer = answer;
        }

        public void call(int id, String text, String sheet) {
            this.add((int)id, (String)text, (Kind)Kind.CALL).call = sheet;
        }

        public void arrow(int from, int to) {
            this.arrows.add(new Arrow(from, "", to));
        }

        public void arrow(int from, String answer, int to) {
            this.arrows.add(new Arrow(from, answer, to));
        }
    }

    private record Arrow(int from, String answer, int to) {
    }

    static final class Node {
        final Sheet sheet;
        final int id;
        final String text;
        final Kind kind;
        Question question;
        Action action;
        String answer;
        String call;
        Sheet target;
        final Map<String, Node> on = new LinkedHashMap<String, Node>();

        Node(Sheet sheet, int id, String text, Kind kind) {
            this.sheet = sheet;
            this.id = id;
            this.text = text;
            this.kind = kind;
        }

        String where() {
            return "лист «" + this.sheet.name + "», нода " + this.id + " («" + this.text + "»)";
        }
    }

    static enum Kind {
        TASK,
        TAKE,
        ASK,
        ACT,
        END,
        ANSWER,
        CALL;

    }
}

