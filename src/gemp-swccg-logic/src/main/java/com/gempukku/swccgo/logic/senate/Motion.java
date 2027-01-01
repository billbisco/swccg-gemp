package com.gempukku.swccgo.logic.senate;

import com.gempukku.swccgo.common.Agenda;
import com.gempukku.swccgo.common.Side;

import java.util.ArrayList;
import java.util.List;

/** What the Senate debates: the Political Effects of the Coruscant set and other Effects that sound like a motion. */
public enum Motion {
    ASCERTAINING_THE_TRUTH("12_40", Side.LIGHT, "Ascertaining The Truth", Agenda.ORDER, 13, HouseRule.NONE, Law.INTELLIGENCE, "That a commission be sent to find out what everybody already knows."),
    I_WILL_NOT_DEFER("12_43", Side.LIGHT, "I Will Not Defer", Agenda.PEACE, 11, HouseRule.TELEVISED, Law.FUNDS, "That the Senate stop talking about Naboo and do something about Naboo."),
    PLEA_TO_THE_COURT("12_45", Side.LIGHT, "Plea To The Court", Agenda.JUSTICE, 12, HouseRule.NONE, Law.APPEAL, "That the courts hear the case of Naboo this century."),
    THE_GRAVEST_OF_CIRCUMSTANCES("12_48", Side.LIGHT, "The Gravest Of Circumstances", Agenda.TAXATION, 10, HouseRule.NONE, Law.TAX, "That an invasion be treated as an invasion for tax purposes."),
    SECURITY_CONTROL("12_47", Side.LIGHT, "Security Control", Agenda.ORDER, 14, HouseRule.CLOSED, Law.WHIPS, "That the doors be locked until the vote is over."),
    SECURE_ROUTE("12_46", Side.LIGHT, "Secure Route", Agenda.PEACE, 13, HouseRule.LULLED, Law.EXPRESS, "That the trade routes be safe, open, and marked on a map."),
    A_VERGENCE_IN_THE_FORCE("12_38", Side.LIGHT, "A Vergence In The Force", Agenda.JUSTICE, 12, HouseRule.PACKED, Law.STAFF, "That midi-chlorians be counted in the next census."),
    CREDITS_WILL_DO_FINE("12_42", Side.LIGHT, "Credits Will Do Fine", Agenda.TAXATION, 11, HouseRule.TELEVISED, Law.FUNDS, "That Republic credits be accepted on Tatooine."),
    ANOTHER_PATHETIC_LIFEFORM("12_39", Side.LIGHT, "Another Pathetic Lifeform", Agenda.JUSTICE, 11, HouseRule.NONE, Law.MORALE, "That Gungans be recognized as an intelligent species, with one exception."),

    ACCEPTING_TRADE_FEDERATION_CONTROL("12_127", Side.DARK, "Accepting Trade Federation Control", Agenda.TAXATION, 12, HouseRule.NONE, Law.FUNDS, "That the Trade Federation look after Naboo, just for the time being."),
    MOTION_SUPPORTED("12_137", Side.DARK, "Motion Supported", Agenda.WEALTH, 13, HouseRule.PACKED, Law.STAFF, "That a commission be appointed to appoint a commission."),
    OUR_BLOCKADE_IS_PERFECTLY_LEGAL("12_138", Side.DARK, "Our Blockade Is Perfectly Legal", Agenda.BLOCKADE, 11, HouseRule.NONE, Law.TAX, "That a blockade with the proper paperwork is not a blockade."),
    THIS_IS_OUTRAGEOUS("12_142", Side.DARK, "This Is Outrageous!", Agenda.TRADE, 10, HouseRule.TELEVISED, Law.MORALE, "That Naboo apologize to our battleships."),
    ENTER_THE_BUREAUCRAT("12_133", Side.DARK, "Enter The Bureaucrat", Agenda.AMBITION, 14, HouseRule.CLOSED, Law.WHIPS, "That form 1138 be submitted in triplicate, this one included."),
    ALLEGATIONS_OF_CORRUPTION("12_128", Side.DARK, "Allegations Of Corruption", Agenda.AMBITION, 10, HouseRule.NONE, Law.APPEAL, "That the Chancellor explain himself. Slowly."),
    BEGIN_LANDING_YOUR_TROOPS("12_130", Side.DARK, "Begin Landing Your Troops", Agenda.BLOCKADE, 12, HouseRule.TELEVISED, Law.EXPRESS, "That tourists may arrive in landing craft, in formation."),
    DO_THEY_HAVE_A_CODE_CLEARANCE("12_131", Side.DARK, "Do They Have A Code Clearance?", Agenda.WEALTH, 13, HouseRule.NONE, Law.INTELLIGENCE, "That every ship state its business, and what its business is worth."),
    MIND_TRICKS_DONT_WORK_ON_ME("12_136", Side.DARK, "Mind Tricks Don't Work On Me", Agenda.TRADE, 11, HouseRule.LULLED, Law.FUNDS, "That mind tricks not be legal tender.");

    private final String _blueprintId;
    private final Side _side;
    private final String _title;
    private final Agenda _agenda;
    private final int _patience;
    private final HouseRule _rule;
    private final Law _law;
    private final String _resolution;

    Motion(String blueprintId, Side side, String title, Agenda agenda, int patience, HouseRule rule, Law law, String resolution) {
        _blueprintId = blueprintId;
        _side = side;
        _title = title;
        _agenda = agenda;
        _patience = patience;
        _rule = rule;
        _law = law;
        _resolution = resolution;
    }

    /** The motions one side may propose. */
    public static List<Motion> of(Side side) {
        List<Motion> motions = new ArrayList<>();
        for (Motion motion : values())
            if (motion._side == side)
                motions.add(motion);
        return motions;
    }

    public String getBlueprintId() {
        return _blueprintId;
    }

    public Side getSide() {
        return _side;
    }

    public String getTitle() {
        return _title;
    }

    /** A delegate with this agenda is worth 2 more. */
    public Agenda getAgenda() {
        return _agenda;
    }

    /** The rancor at which the chamber breaks into an uproar. */
    public int getPatience() {
        return _patience;
    }

    public HouseRule getRule() {
        return _rule;
    }

    public Law getLaw() {
        return _law;
    }

    /** The motion in a sentence. */
    public String getResolution() {
        return _resolution;
    }
}
