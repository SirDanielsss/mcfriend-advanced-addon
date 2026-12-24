package net.donila.friend.nodes;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.Set;
import net.donila.friend.McFriend;
import net.donila.friend.entity.BoryaEntity;
import net.donila.friend.task.Gaze;
import net.donila.friend.task.Task;

public final class TreeTask implements Task {
    static final int STEP_LIMIT = 256;
    private final Tree tree;
    private final Run run = new Run();
    private Tree.Node at;
    private boolean started;
    private final Deque<Tree.Node> calls = new ArrayDeque<>();
    private final Deque<Tree.Node> entryCalls = new ArrayDeque<>();
    private Tree.Node finished;

    TreeTask(Tree tree) {
        this.tree = tree;
    }

    @Override
    public String name() {
        return this.tree.name;
    }

    @Override
    public int rank() {
        return this.tree.rank;
    }

    @Override
    public String doing() {
        if (this.at == null) {
            return "";
        }

        if (this.at.kind == Tree.Kind.ACT && this.started) {
            String doing = this.at.action.doing();
            if (!doing.isEmpty()) {
                return doing;
            }
        }

        return this.at.text;
    }

    @Override
    public boolean claims(BoryaEntity who) {
        this.run.bind(who);
        return this.run.level == null ? false : this.entry() != null;
    }

    @Override
    public void begin(BoryaEntity who) {
        this.run.bind(who);
        this.run.forget();
        this.at = null;
        this.started = false;
        this.finished = null;
        this.calls.clear();
        Tree.Node first = this.entry();
        if (first == null) {
            this.finished = this.tree.main.start;
        } else {
            this.calls.addAll(this.entryCalls);
            this.at = first;
        }
    }

    @Override
    public void tick(BoryaEntity who) {
        this.run.bind(who);
        if (this.at != null && this.finished == null) {
            this.walk();
            if (this.finished == null && this.at != null && this.started && !this.at.action.gazes() && this.run.lookAt != null && this.run.lookAt.isAlive()) {
                Gaze.eye3(who, this.run.lookAt);
            }
        }
    }

    @Override
    public boolean done(BoryaEntity who) {
        this.run.bind(who);
        if (this.finished != null) {
            if (this.finished.kind == Tree.Kind.END) {
                McFriend.LOGGER.info("Боря: «{}» — дошёл до «{}» (нода {})", new Object[]{this.tree.name, this.finished.text, this.finished.id});
            }

            return true;
        } else {
            return this.at == null || this.run.level == null;
        }
    }

    @Override
    public void end(BoryaEntity who) {
        this.run.bind(who);
        if (this.at != null && this.at.kind == Tree.Kind.ACT && this.started) {
            try {
                this.at.action.stop(this.run);
            } catch (RuntimeException fault) {
                throw new IllegalStateException(this.at.where() + ": не убралось за действием", fault);
            }
        }

        Gaze.release2(who, this.run.lookAt);
        this.at = null;
        this.started = false;
        this.finished = null;
        this.calls.clear();
        this.run.forget();
    }

    private Tree.Node entry() {
        this.entryCalls.clear();
        Tree.Node node = this.tree.main.start;

        for (int steps = 0; steps <= 256; steps++) {
            switch (node.kind) {
                case TASK:
                case TAKE:
                    node = this.follow(node, "");
                    break;
                case ASK:
                    node = this.follow(node, this.ask(node));
                    break;
                case CALL:
                    this.entryCalls.push(node);
                    node = node.target.start;
                    break;
                case ANSWER:
                    if (this.entryCalls.isEmpty()) {
                        throw new IllegalStateException(node.where() + ": «ответ» без зова — возвращаться некуда");
                    }

                    node = this.follow(this.entryCalls.pop(), node.answer);
                    break;
                case ACT:
                    return node;
                case END:
                    return null;
            }
        }

        throw new IllegalStateException(node.where() + ": до первого действия больше 256 нод подряд — кольцо одними вопросами");
    }

    private void walk() {
        Set<Tree.Node> startedNow = null;

        for (int steps = 0; steps <= 256; steps++) {
            Tree.Node node = this.at;
            switch (node.kind) {
                case TASK:
                case TAKE:
                    this.at = this.follow(node, "");
                    break;
                case ASK:
                    this.at = this.follow(node, this.ask(node));
                    break;
                case CALL:
                    this.calls.push(node);
                    this.at = node.target.start;
                    break;
                case ANSWER:
                    if (this.calls.isEmpty()) {
                        throw new IllegalStateException(node.where() + ": «ответ» без зова — возвращаться некуда");
                    }

                    this.at = this.follow(this.calls.pop(), node.answer);
                    break;
                case ACT:
                    Step step;
                    if (!this.started) {
                        if (startedNow == null) {
                            startedNow = new HashSet<>();
                        }

                        if (!startedNow.add(node)) {
                            return;
                        }

                        this.started = true;
                        step = this.act(node, true);
                    } else {
                        step = this.act(node, false);
                    }

                    if (step.running()) {
                        return;
                    }

                    this.started = false;
                    this.at = this.follow(node, step.outcome());
                    break;
                case END:
                    this.finished = node;
                    return;
            }
        }

        throw new IllegalStateException(this.at.where() + ": за один тик больше 256 нод — кольцо, в котором нечего ждать");
    }

    private String ask(Tree.Node node) {
        try {
            return node.question.ask(this.run);
        } catch (RuntimeException fault) {
            throw new IllegalStateException(node.where() + ": вопрос упал", fault);
        }
    }

    private Step act(Tree.Node node, boolean first) {
        try {
            return first ? node.action.start(this.run) : node.action.tick(this.run);
        } catch (RuntimeException fault) {
            throw new IllegalStateException(node.where() + ": действие упало", fault);
        }
    }

    private Tree.Node follow(Tree.Node node, String answer) {
        Tree.Node next = node.on.get(answer);
        if (next == null) {
            throw new IllegalStateException(
                node.where() + ": ответ «" + answer + "», а стрелки с таким ответом нет. Стрелки: " + String.join(", ", node.on.keySet())
            );
        } else {
            return next;
        }
    }
}
