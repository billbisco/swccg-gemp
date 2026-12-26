package com.gempukku.swccgo.logic.senatebattle;

import com.gempukku.swccgo.common.Agenda;

import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/** One motion before the Senate: what it is about and who likes it. What is said about it is in the script. */
public final class Motion {
    private final String _id;
    private final String _blueprintId;
    private final String _title;
    private final Issue _issue;
    private final String _resolution;
    private final Set<Agenda> _for;
    private final Set<Agenda> _against;
    private final Twist _twist;
    private final Position _pro;

    /**
     * @param id          "RANCOR_FREEDOM"
     * @param blueprintId the card shown
     * @param title       the title of that card
     * @param issue       the issue the consciences go by
     * @param resolution  the motion in a sentence
     * @param forIt       the agendas that are for it
     * @param againstIt   the agendas that are against it
     * @param twist       what is different while it is debated, or {@link Twist#NONE}
     * @param pro         the position of those who care for the issue: AGAINST a motion that numbers be banned, when the issue is science
     */
    public Motion(String id, String blueprintId, String title, Issue issue, String resolution, Collection<Agenda> forIt, Collection<Agenda> againstIt, Twist twist, Position pro) {
        _id = id;
        _blueprintId = blueprintId;
        _title = title;
        _issue = issue;
        _resolution = resolution;
        _for = copy(forIt);
        _against = copy(againstIt);
        _twist = twist == null ? Twist.NONE : twist;
        _pro = pro == null ? Position.FOR : pro;
    }

    /** A motion that is good for its issue. */
    public Motion(String id, String blueprintId, String title, Issue issue, String resolution, Collection<Agenda> forIt, Collection<Agenda> againstIt, Twist twist) {
        this(id, blueprintId, title, issue, resolution, forIt, againstIt, twist, Position.FOR);
    }

    private static Set<Agenda> copy(Collection<Agenda> agendas) {
        Set<Agenda> copy = EnumSet.noneOf(Agenda.class);
        copy.addAll(agendas);
        return Collections.unmodifiableSet(copy);
    }

    public String getId() {
        return _id;
    }

    public String getBlueprintId() {
        return _blueprintId;
    }

    public String getTitle() {
        return _title;
    }

    public Issue getIssue() {
        return _issue;
    }

    public String getResolution() {
        return _resolution;
    }

    public Set<Agenda> getAgendas(Position position) {
        return position == Position.FOR ? _for : _against;
    }

    public Twist getTwist() {
        return _twist;
    }

    /** The position of those who are for the issue itself. */
    public Position getPro() {
        return _pro;
    }

    /** What the conscience of a politician says about this motion, or null when it says nothing. */
    public Position getConscience(Politician politician) {
        Position stance = politician.getConscience().get(_issue);
        return stance == null || _pro == Position.FOR ? stance : stance.opposite();
    }

    /** Where a politician stands on this motion on the side with this position. Being torn beats being on message. */
    public Standing standing(Politician politician, Position position) {
        if (position == null)
            return Standing.PLAIN;
        Position conscience = getConscience(politician);
        if (conscience != null)
            return conscience == position ? Standing.MESSAGE : Standing.TORN;
        return Collections.disjoint(politician.getAgendas(), getAgendas(position)) ? Standing.PLAIN : Standing.MESSAGE;
    }

    @Override
    public String toString() {
        return _id;
    }
}
