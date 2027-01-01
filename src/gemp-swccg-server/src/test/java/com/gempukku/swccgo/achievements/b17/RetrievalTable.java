package com.gempukku.swccgo.achievements.b17;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * Force retrieval with real cards. Light's starting location is a space system (Tibrin), Dark's a site.
 * <ul>
 *   <li>All Wings Report In (7_82, Light) and Short Range Fighters (7_262, Dark), Used Interrupts: "Once per game, target
 *   one non-unique starfighter on table. Draw destiny. If destiny &lt; X, retrieve X Force, where X = number of copies of
 *   that card you have on table." X-wings (1_146) and TIE Fighters (1_304) are non-unique.</li>
 *   <li>Nar Shaddaa Wind Chimes (6_72, Light) and Abyssin Ornament (6_151, Dark): the same for a non-unique character.
 *   The filler Rebel Troopers and Stormtroopers are non-unique.</li>
 *   <li>Secret Plans (7_240, Dark Effect) and Aim High (13_4, Light Defensive Shield): "whenever opponent retrieves X
 *   cards, opponent must first use X Force or that retrieval is canceled."</li>
 *   <li>Imbalance (4_144, Dark Used Interrupt): "If opponent just retrieved Force, opponent must lose X Force, where X =
 *   one-half the number of cards retrieved (round up)." GEMP offers it after each card retrieved.</li>
 *   <li>On The Edge (1_101, Light Lost Interrupt): "Use 1 Force and target one Rebel (on table) of ability &gt; 2 ... You
 *   may retrieve that amount from your Lost Pile if you now draw destiny &gt; chosen number." Sense (1_267, Dark Used
 *   Interrupt): "Cancel one Interrupt ... by drawing a destiny &lt; ability of your highest-ability character on
 *   table." Darth Vader (1_168) has ability 6.</li>
 *   <li>The combo card Sense &amp; Uncertain Is The Future (10_46, Dark, Reflections II): its USED half is Sense.
 *   Alter &amp; Collateral Damage (V) (214_1, Dark, Virtual Set 14), LOST: "Target an Effect, Political Effect, or Utinni
 *   Effect, and one of your characters on table. Draw destiny. If destiny &lt; character's ability, target Effect is
 *   canceled." (The Reflections II Alter &amp; Collateral Damage, 10_30, targets only a normal Effect in GEMP.) Kessel Run (1_52, Light Utinni
 *   Effect: "Deploy on Kessel. Target one of your smugglers at another system. ... 'retrieve' X Lost Force") is deployed
 *   on Kessel (1_126) targeting Han Solo (1_11, a smuggler) piloting Luminous (9_77) at Light's system.</li>
 * </ul>
 * Every retrieval destiny is prepared as 0, so "destiny &lt; X" always succeeds.
 */
final class RetrievalTable {
    private RetrievalTable() {
    }

    /** The responses between an Interrupt's target and the first card retrieved, in the order the game asks them. */
    private static final List<String> BEFORE_FIRST_CARD = List.of("Playing", "COST_TO_DRAW_DESTINY_CARD",
            "ABOUT_TO_DRAW_DESTINY_CARD", "DESTINY_DRAWN", "COMPLETE_DESTINY_DRAW", "DRAWING_DESTINY_COMPLETE",
            "FORCE_RETRIEVAL_INITIATED", "FORCE_RETRIEVAL_ABOUT_TO_RETRIEVE");

    static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("allWings", "7_82");
                    put("chimes", "6_72");
                    put("aimHigh", "13_4");
                    put("edge", "1_101");
                    put("luke", "1_19");
                    put("kesselRun", "1_52");
                    put("kessel", "1_126");
                    put("luminous", "9_77");
                    put("han", "1_11");
                    for (int i = 1; i <= 5; i++)
                        put("xwing" + i, "1_146");
                }},
                new HashMap<>() {{
                    put("shortRange", "7_262");
                    put("abyssin", "6_151");
                    put("plans", "7_240");
                    put("imbalance", "4_144");
                    put("fear", "4_141");
                    put("sense", "1_267");
                    put("senseCombo", "10_46");
                    put("alterCombo", "214_1");
                    put("vader", "1_168");
                    for (int i = 1; i <= 5; i++)
                        put("tie" + i, "1_304");
                }},
                30, 30,
                StartingSetup.DefaultLSSpaceSystem, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    /**
     * 10 filler cards in each player's Lost Pile, to be retrieved, and every Interrupt in its owner's hand. Call it before
     * skipping to the phase where the cards are played: a player's action list is made when the phase starts.
     */
    static void setUp(VirtualTableScenario scn) {
        for (int i = 21; i <= 30; i++) {
            scn.MoveCardsToTopOfLSLostPile(scn.GetLSFiller(i));
            scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(i));
        }
        scn.MoveCardsToLSHand(scn.GetLSCard("allWings"), scn.GetLSCard("chimes"), scn.GetLSCard("edge"));
        scn.MoveCardsToDSHand(scn.GetDSCard("shortRange"), scn.GetDSCard("abyssin"), scn.GetDSCard("imbalance"),
                scn.GetDSCard("fear"), scn.GetDSCard("sense"));
    }

    /** {@code count} X-wings at Light's system. */
    static void lightStarfighters(VirtualTableScenario scn, int count) {
        for (int i = 1; i <= count; i++)
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("xwing" + i));
    }

    /** {@code count} TIE Fighters at Light's system. */
    static void darkStarfighters(VirtualTableScenario scn, int count) {
        for (int i = 1; i <= count; i++)
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("tie" + i));
    }

    /** {@code count} Rebel Troopers (Light's filler) at Dark's site. */
    static void lightTroopers(VirtualTableScenario scn, int count) {
        for (int i = 1; i <= count; i++)
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSFiller(i));
    }

    /** {@code count} Stormtroopers (Dark's filler) at Dark's site. */
    static void darkTroopers(VirtualTableScenario scn, int count) {
        for (int i = 1; i <= count; i++)
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSFiller(i));
    }

    /** Light plays All Wings Report In on X-wing 1 and retrieves {@code x} (the X-wings on table). Light's control phase. */
    static void lightAllWings(VirtualTableScenario scn, int x) {
        int lost = scn.GetLSLostPileCount();
        lightPlays(scn, scn.GetLSCard("allWings"), scn.GetLSCard("xwing1"));
        scn.PassAllResponsesUntil("Choose Control action");
        assertEquals("Force retrieved", x, lost - scn.GetLSLostPileCount());
    }

    /** Light plays Nar Shaddaa Wind Chimes on Rebel Trooper 1 and retrieves {@code x} (the troopers on table). */
    static void lightWindChimes(VirtualTableScenario scn, int x) {
        int lost = scn.GetLSLostPileCount();
        lightPlays(scn, scn.GetLSCard("chimes"), scn.GetLSFiller(1));
        scn.PassAllResponsesUntil("Choose Control action");
        assertEquals("Force retrieved", x, lost - scn.GetLSLostPileCount());
    }

    /** Dark plays Short Range Fighters on TIE 1 and retrieves {@code x}. Dark's control phase. */
    static void darkShortRangeFighters(VirtualTableScenario scn, int x) {
        int lost = scn.GetDSLostPileCount();
        darkPlays(scn, scn.GetDSCard("shortRange"), scn.GetDSCard("tie1"));
        scn.PassAllResponsesUntil("Choose Control action");
        assertEquals("Force retrieved", x, lost - scn.GetDSLostPileCount());
    }

    /** Dark plays Abyssin Ornament on Stormtrooper 1 and retrieves {@code x}. */
    static void darkAbyssinOrnament(VirtualTableScenario scn, int x) {
        int lost = scn.GetDSLostPileCount();
        darkPlays(scn, scn.GetDSCard("abyssin"), scn.GetDSFiller(1));
        scn.PassAllResponsesUntil("Choose Control action");
        assertEquals("Force retrieved", x, lost - scn.GetDSLostPileCount());
    }

    /** Dark's Secret Plans is on table; Light plays All Wings Report In (5 X-wings) and uses 5 Force to go on. */
    static void lightPaysSecretPlans(VirtualTableScenario scn) {
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("plans"));
        scn.LSActivateForceCheat(5);
        int force = scn.GetLSForcePileCount();
        int lost = scn.GetLSLostPileCount();
        lightPlays(scn, scn.GetLSCard("allWings"), scn.GetLSCard("xwing1"));
        scn.PassAllResponsesUntil("Do you want to use 5 Force to proceed with Force retrieval?");
        scn.LSChooseYes();
        scn.PassAllResponsesUntil("Choose Control action");
        assertEquals(lost - 5, scn.GetLSLostPileCount());
        assertEquals(force - 5, scn.GetLSForcePileCount());
    }

    /** Dark's Secret Plans is on table; Light plays All Wings Report In (5 X-wings) and will not pay: retrieval canceled. */
    static void lightRefusesSecretPlans(VirtualTableScenario scn) {
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("plans"));
        scn.LSActivateForceCheat(5);
        int force = scn.GetLSForcePileCount();
        int lost = scn.GetLSLostPileCount();
        lightPlays(scn, scn.GetLSCard("allWings"), scn.GetLSCard("xwing1"));
        scn.PassAllResponsesUntil("Do you want to use 5 Force to proceed with Force retrieval?");
        scn.LSChooseNo();
        scn.PassAllResponsesUntil("Choose Control action");
        // Canceled: nothing retrieved, and the 5 Force stay in the Force Pile.
        assertEquals(lost, scn.GetLSLostPileCount());
        assertEquals(force, scn.GetLSForcePileCount());
    }

    /** Light's Aim High is on table; Dark plays Short Range Fighters (5 TIEs) and uses 5 Force to go on. */
    static void darkPaysAimHigh(VirtualTableScenario scn) {
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("aimHigh"));
        scn.DSActivateForceCheat(5);
        int force = scn.GetDSForcePileCount();
        int lost = scn.GetDSLostPileCount();
        darkPlays(scn, scn.GetDSCard("shortRange"), scn.GetDSCard("tie1"));
        scn.PassAllResponsesUntil("Do you want to use 5 Force to proceed with Force retrieval?");
        scn.DSChooseYes();
        scn.PassAllResponsesUntil("Choose Control action");
        assertEquals(lost - 5, scn.GetDSLostPileCount());
        assertEquals(force - 5, scn.GetDSForcePileCount());
    }

    /** Light's Aim High is on table; Dark plays Short Range Fighters (5 TIEs) and will not pay: retrieval canceled. */
    static void darkRefusesAimHigh(VirtualTableScenario scn) {
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("aimHigh"));
        scn.DSActivateForceCheat(5);
        int force = scn.GetDSForcePileCount();
        int lost = scn.GetDSLostPileCount();
        darkPlays(scn, scn.GetDSCard("shortRange"), scn.GetDSCard("tie1"));
        scn.PassAllResponsesUntil("Do you want to use 5 Force to proceed with Force retrieval?");
        scn.DSChooseNo();
        scn.PassAllResponsesUntil("Choose Control action");
        // Canceled: nothing retrieved, and the 5 Force stay in the Force Pile.
        assertEquals(lost, scn.GetDSLostPileCount());
        assertEquals(force, scn.GetDSForcePileCount());
    }

    /**
     * Light plays All Wings Report In (5 X-wings). After the first card comes back, Dark plays Imbalance: X = half of 1,
     * rounded up = 1, so Light loses 1 Force from its Reserve Deck. The other 4 cards are still retrieved.
     */
    static void lightAllWingsAnsweredByImbalance(VirtualTableScenario scn) {
        scn.DSActivateForceCheat(1);
        int lost = scn.GetLSLostPileCount();
        lightPlays(scn, scn.GetLSCard("allWings"), scn.GetLSCard("xwing1"));
        for (String step : BEFORE_FIRST_CARD)
            scn.PassResponses(step);
        for (int i = 0; i < 20 && !scn.DSDecisionAvailable("Just retrieved 5 Force"); i++)
            scn.PlayerPass(scn.GetDecidingPlayer());
        scn.DSPlayCard(scn.GetDSCard("imbalance"));
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponsesUntil("Choose Control action");
        // 5 retrieved out of the Lost Pile, 3 lost into it.
        assertEquals(lost - 5 + 3, scn.GetLSLostPileCount());
    }

    /** Light plays All Wings Report In (5 X-wings) and retrieves 5; then Dark's Fear makes Light lose 1 Force. */
    static void lightAllWingsThenFear(VirtualTableScenario scn) {
        int lost = scn.GetLSLostPileCount();
        lightAllWings(scn, 5);
        scn.DSPlayCard(scn.GetDSCard("fear"));
        scn.PassAllResponses();
        scn.LSChoose("Lose 1 Force from Reserve Deck");
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(lost - 5 + 1, scn.GetLSLostPileCount());
    }

    /**
     * Luke (ability 4) is at Dark's site with Vader (ability 6). Light plays On The Edge on Luke (choosing 1); Dark answers
     * with Sense on Vader and draws 1 (&lt; 6): On The Edge is canceled before it retrieves. Skips to Light's control phase.
     */
    static void senseCancelsOnTheEdge(VirtualTableScenario scn) {
        senseCancelsOnTheEdge(scn, "sense");
    }

    /** {@link #senseCancelsOnTheEdge(VirtualTableScenario)} with Dark's {@code senseKey} (Sense or Sense &amp; Uncertain Is The Future) in hand. */
    static void senseCancelsOnTheEdge(VirtualTableScenario scn, String senseKey) {
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke, vader);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(1);
        scn.PrepareDSDestiny(1);
        int lost = scn.GetLSLostPileCount();
        scn.LSPlayCard(scn.GetLSCard("edge"));
        scn.LSExpectDecision("Choose Rebel");
        scn.LSChooseCard(luke);
        scn.LSExpectDecision("Choose a number");
        scn.LSDecided(1);
        scn.PassResponses("Use 1 Force");
        scn.DSExpectDecision("Playing");
        scn.DSPlayCard(scn.GetDSCard(senseKey));
        scn.DSExpectDecision("Choose a highest-ability character");
        scn.DSChooseCard(vader);
        scn.PassAllResponsesUntil("Choose Control action");
        // Nothing retrieved; the canceled On The Edge is the one new card in Light's Lost Pile.
        assertEquals(lost + 1, scn.GetLSLostPileCount());
    }

    /**
     * Light deploys Kessel Run on Kessel, targeting Han Solo aboard Luminous at Light's system. Dark answers in the same
     * deploy phase with {@code alterKey} on Kessel Run and Vader (ability 6, at Dark's site), drawing 1 (&lt; 6): Kessel
     * Run is canceled. Call after {@link #setUp}; it puts Kessel Run and {@code alterKey} in the players' hands itself.
     */
    static void alterCancelsKesselRun(VirtualTableScenario scn, String alterKey) {
        var kesselRun = scn.GetLSCard("kesselRun");
        var kessel = scn.GetLSCard("kessel");
        var luminous = scn.GetLSCard("luminous");
        var han = scn.GetLSCard("han");
        var vader = scn.GetDSCard("vader");
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), luminous);
        scn.BoardAsPilot(luminous, han);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        scn.MoveCardsToLSHand(kesselRun);
        scn.MoveCardsToDSHand(scn.GetDSCard(alterKey));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSActivateForceCheat(2);

        scn.LSDeployCard(kesselRun);
        scn.LSChooseCard(kessel);
        scn.LSChooseCard(han);
        scn.PassAllResponses();
        assertEquals(kessel, kesselRun.getAttachedTo());

        scn.PrepareDSDestiny(1);
        scn.DSPlayCard(scn.GetDSCard(alterKey));
        scn.DSChooseCard(kesselRun);
        scn.DSChooseCard(vader);
        scn.PassAllResponses();
        // Destiny 1 < Vader's ability 6.
        // A canceled card goes to its owner's Lost Pile, on top.
        assertEquals(Zone.TOP_OF_LOST_PILE, kesselRun.getZone());
    }

    private static void lightPlays(VirtualTableScenario scn, PhysicalCardImpl interrupt, PhysicalCardImpl target) {
        scn.PrepareLSDestiny(0);
        scn.LSPlayCard(interrupt, "Target");
        scn.LSChooseCard(target);
    }

    private static void darkPlays(VirtualTableScenario scn, PhysicalCardImpl interrupt, PhysicalCardImpl target) {
        scn.PrepareDSDestiny(0);
        scn.DSPlayCard(interrupt, "Target");
        scn.DSChooseCard(target);
    }
}
