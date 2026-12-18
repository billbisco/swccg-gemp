package com.gempukku.swccgo.achievements.b23;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

/**
 * Creature rows of batch 23, played with the creatures' own cards.
 * <ul>
 *   <li>Light: Luke's T-16 Skyhopper (102_4, "May 'bullseye' one Womp Rat per turn") piloted by Luke (1_19); the
 *   plain Incom T-16 Skyhopper (2_75); Rebel Troopers (1_28, power 1); R2-D2 (2_14); an X-wing (1_146) flown by a
 *   Rebel Pilot (1_27); Light's Space Slug (4_6) and Mynock (4_4); Death Star: Trash Compactor (1_125) and
 *   Dagobah: Swamp (4_87).</li>
 *   <li>Dark: Womp Rat (7_215); Dianoga (2_110, ferocity = power of its last meal + destiny, habitat Trash
 *   Compactor); Dragonsnake (4_109, ferocity 3 + destiny, habitat swamps, may attack droids); Frozen Dinner (3_102,
 *   Immediate Effect on an opponent's character alone at Wampa Cave) and the Virtual Frozen Dinner (1240_24, an
 *   Effect deployed on table); Dark's Space Slug (4_112) and Mynock (4_110); a TIE Fighter (1_304) flown by an
 *   Imperial Pilot (1_180); Stormtrooper (1_194); Hoth (3_143) with its Big One sector (4_156) and the Big One's
 *   Belly site (4_157); Hoth: Wampa Cave (3_150); Tatooine: Desert (6_169).</li>
 * </ul>
 * Space Slug: "Ferocity = two destiny ... Attacks starfighters (defeated cards are eaten or relocated to Belly,
 * opponent of victim chooses)." Mynock: "Parasite: Starfighter."
 */
final class CreatureTable {
    private CreatureTable() {
    }

    static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("t16", "102_4");
                    put("incom", "2_75");
                    put("luke", "1_19");
                    put("trooper", "1_28");
                    put("trooper2", "1_28");
                    put("r2", "2_14");
                    put("compactor", "1_125");
                    put("swamp", "4_87");
                    put("xwing", "1_146");
                    put("pilot", "1_27");
                    put("slug", "4_6");
                    put("mynock", "4_4");
                }},
                new HashMap<>() {{
                    put("rat", "7_215");
                    put("rat2", "7_215");
                    put("dianoga", "2_110");
                    put("dragonsnake", "4_109");
                    put("dinner", "3_102");
                    put("vdinner", "1240_24");
                    put("cave", "3_150");
                    put("desert", "6_169");
                    put("slug", "4_112");
                    put("mynock", "4_110");
                    put("bigone", "4_156");
                    put("belly", "4_157");
                    put("hoth", "3_143");
                    put("tie", "1_304");
                    put("tiepilot", "1_180");
                    put("stormtrooper", "1_194");
                }},
                10,
                10,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /** Dark's creature attacks in Dark's battle phase; the attack's destiny draws come from the prepared destinies. */
    static void darkCreatureAttacks(VirtualTableScenario scn, PhysicalCardImpl creature, int... destinies) {
        scn.SkipToPhase(Phase.BATTLE);
        for (int destiny : destinies)
            scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(creature, "Initiate attack");
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponsesUntil("Choose Battle action");
    }

    /** Hoth, the Big One and its Belly on table; {@code cards} at the Big One. */
    static com.gempukku.swccgo.game.PhysicalCardImpl bigOne(VirtualTableScenario scn, PhysicalCardImpl... cards) {
        var bigOne = scn.GetDSCard("bigone");
        scn.MoveLocationToTable(scn.GetDSCard("hoth"));
        scn.MoveLocationToTable(bigOne);
        scn.MoveLocationToTable(scn.GetDSCard("belly"));
        scn.MoveCardsToLocation(bigOne, cards);
        return bigOne;
    }

    /**
     * Dark's deploy phase, then the Light X-wing (with its pilot) and Dark's Space Slug at the Big One. The cards go
     * on table after the control phase, so no control phase passes with starships at the asteroid sector (its
     * asteroid destiny would draw a random card); then on to Dark's battle phase.
     */
    static void darkSlugTable(VirtualTableScenario scn) {
        scn.SkipToPhase(Phase.DEPLOY);
        bigOne(scn, scn.GetDSCard("slug"), scn.GetLSCard("xwing"));
        scn.BoardAsPilot(scn.GetLSCard("xwing"), scn.GetLSCard("pilot"));
        scn.SkipToPhase(Phase.BATTLE);
    }

    /** Light's deploy phase, the Dark TIE Fighter (with its pilot) and Light's Space Slug at the Big One, then battle. */
    static void lightSlugTable(VirtualTableScenario scn) {
        scn.SkipToLSTurn(Phase.DEPLOY);
        bigOne(scn, scn.GetLSCard("slug"), scn.GetDSCard("tie"));
        scn.BoardAsPilot(scn.GetDSCard("tie"), scn.GetDSCard("tiepilot"));
        scn.SkipToPhase(Phase.BATTLE);
    }

    /** Dark's Space Slug attacks the X-wing in Dark's battle phase with two ferocity destinies. */
    private static void darkSlugAttack(VirtualTableScenario scn, int destiny1, int destiny2) {
        scn.PrepareDSDestiny(destiny1);
        scn.PrepareDSDestiny(destiny2);
        scn.DSUseCardAction(scn.GetDSCard("slug"), "Initiate attack");
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
    }

    /** 4 + 4 = 8 beats the X-wing; Dark (the victim's opponent) has it eaten. */
    static void darkSlugEatsXwing(VirtualTableScenario scn) {
        darkSlugAttack(scn, 4, 4);
        scn.PassAllResponses();
        scn.DSExpectDecision("instead of eaten?");
        scn.DSChooseNo();
        scn.PassAllResponses();
        // The X-wing and its pilot go to Light's Lost Pile; Light picks the order.
        scn.LSExpectDecision("Choose card to put on Lost Pile");
        scn.LSChooseCard(scn.GetLSCard("xwing"));
        scn.PassAllResponses();
    }

    /** 4 + 4 = 8 beats the X-wing; Dark has it relocated to the Belly. */
    static void darkSlugSendsXwingToBelly(VirtualTableScenario scn) {
        darkSlugAttack(scn, 4, 4);
        scn.PassAllResponses();
        scn.DSExpectDecision("instead of eaten?");
        scn.DSChooseYes();
        scn.PassAllResponses();
    }

    /** 0 + 0 = 0 does not beat the X-wing: no defeat, no Belly question. */
    static void darkSlugMissesXwing(VirtualTableScenario scn) {
        darkSlugAttack(scn, 0, 0);
        scn.PassAllResponsesUntil("Choose Battle action");
    }

    /** Light's Space Slug attacks the TIE Fighter in Light's battle phase (4 + 4 = 8). */
    private static void lightSlugAttack(VirtualTableScenario scn) {
        scn.PrepareLSDestiny(4);
        scn.PrepareLSDestiny(4);
        scn.LSUseCardAction(scn.GetLSCard("slug"), "Initiate attack");
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponses();
        scn.LSExpectDecision("instead of eaten?");
    }

    /** Light's Space Slug beats the TIE Fighter; Light has it eaten (Dark then picks the cards it loses). */
    static void lightSlugEatsTie(VirtualTableScenario scn) {
        lightSlugAttack(scn);
        scn.LSChooseNo();
        scn.PassAllResponses();
        scn.DSExpectDecision("Choose card to put on Lost Pile");
        scn.DSChooseCard(scn.GetDSCard("tie"));
        scn.PassAllResponses();
    }

    /** Light's Space Slug beats the TIE Fighter; Light has it relocated to the Belly. */
    static void lightSlugSendsTieToBelly(VirtualTableScenario scn) {
        lightSlugAttack(scn);
        scn.LSChooseYes();
        scn.PassAllResponses();
    }
}
