package com.gempukku.swccgo.achievements.b22;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import java.util.HashMap;
import java.util.function.Consumer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * The Jabba's Palace Sealed Deck objectives, each deployed by its own startup text and flipped by occupying two
 * battleground sites, as the Objectives group's tests flip them. Both back sides: "While this side up, once per turn
 * you may cancel a Force drain or a just-drawn battle destiny by placing here from hand a copy of your Rep."
 * <ul>
 *   <li>Light: Agents In The Court / No Love For The Empire (Tatooine: Hutt Trade Route, Jabba's Palace: Audience
 *   Chamber, Chewbacca as the Rep). Dark starts at Tatooine: Marketplace.</li>
 *   <li>Dark: My Kind Of Scum / Fearless And Inventive (Tatooine: Desert Heart, Jabba's Palace: Audience Chamber, Bib
 *   Fortuna as the Rep). Light starts at Tatooine: Mos Espa.</li>
 * </ul>
 * Each side holds two more copies of its Rep to cancel with.
 */
final class RepObjectives {
    private RepObjectives() {
    }

    private static StartingSetup startup(HashMap<String, String> cards, Consumer<VirtualTableScenario> choices) {
        return new StartingSetup() {
            @Override
            public HashMap<String, String> Cards() {
                return new HashMap<>(cards);
            }

            @Override
            public void Setup(VirtualTableScenario scn) {
                choices.accept(scn);
            }
        };
    }

    /** Light's Agents In The Court; Dark has Darth Vader to battle with. */
    static VirtualTableScenario lightTable() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("chewie2", "2_3"); // Chewbacca
                    put("chewie3", "2_3"); // Chewbacca
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                }},
                20,
                20,
                startup(new HashMap<>() {{
                    put("objective", "112_1"); // Agents In The Court / No Love For The Empire
                    put("route", "112_9"); // Tatooine: Hutt Trade Route (Desert)
                    put("audience", "6_81"); // Jabba's Palace: Audience Chamber
                    put("chewie", "2_3"); // Chewbacca: the Rep
                }}, scn -> {
                    scn.LSChoose("Left");
                    scn.LSChooseCard(scn.GetLSCard("route"));
                    // Three Chewbaccas are in the deck: the startup asks which is the Rep.
                    scn.LSChooseCard(scn.GetLSCard("chewie"));
                }),
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /** Dark's My Kind Of Scum; Light has Luke Skywalker to battle with. */
    static VirtualTableScenario darkTable() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("bib2", "6_98"); // Bib Fortuna
                    put("bib3", "6_98"); // Bib Fortuna
                }},
                20,
                20,
                StartingSetup.LSStartingLocation("11_43"), // Tatooine: Mos Espa
                startup(new HashMap<>() {{
                    put("objective", "112_15"); // My Kind Of Scum / Fearless And Inventive
                    put("heart", "112_20"); // Tatooine: Desert Heart
                    put("audience", "6_162"); // Jabba's Palace: Audience Chamber
                    put("bib", "6_98"); // Bib Fortuna: the Rep
                }}, scn -> {
                    scn.DSChoose("Left");
                    scn.DSChooseCard(scn.GetDSCard("heart"));
                    // Three Bib Fortunas are in the deck: the startup asks which is the Rep.
                    scn.DSChooseCard(scn.GetDSCard("bib"));
                }),
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    /**
     * Rebel Troopers occupy the Hutt Trade Route and the Audience Chamber, a Stormtrooper is at Dark's Tatooine:
     * Marketplace, and Light holds one copy of Chewbacca. At Dark's first control phase Agents In The Court flips.
     */
    static void flipLight(VirtualTableScenario scn) {
        scn.MoveCardsToLocation(scn.GetLSCard("route"), scn.GetLSFiller(1));
        scn.MoveCardsToLocation(scn.GetLSCard("audience"), scn.GetLSFiller(2));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSFiller(1));
        scn.MoveCardsToLSHand(scn.GetLSCard("chewie2"));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.GetLSCard("objective").isFlipped());
    }

    /**
     * Stormtroopers occupy Desert Heart and the Audience Chamber and a Rebel Trooper is at Light's Tatooine: Mos Espa.
     * At Dark's first control phase My Kind Of Scum flips.
     */
    static void flipDark(VirtualTableScenario scn) {
        scn.MoveCardsToLocation(scn.GetDSCard("heart"), scn.GetDSFiller(1));
        scn.MoveCardsToLocation(scn.GetDSCard("audience"), scn.GetDSFiller(2));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSFiller(1));
        scn.SkipToPhase(Phase.CONTROL);
        assertTrue(scn.GetDSCard("objective").isFlipped());
    }

    /** Dark drains at the Marketplace; Light cancels it by placing {@code copy} of Chewbacca (its only card in hand) on the objective. */
    static void lightCancelsDrain(VirtualTableScenario scn, String copy) {
        scn.DSForceDrainAt(scn.GetDSStartingLocation());
        scn.LSExpectDecision("Force drain initiated");
        scn.LSChooseAction("Cancel Force drain");
        scn.PassAllResponses();
        assertEquals(Zone.STACKED, scn.GetLSCard(copy).getZone());
        assertEquals(0, scn.GetLSHandCount());
    }

    /** Dark drains 1 at the Marketplace; Light has no copy of Chewbacca left and loses 1 Force. */
    static void darkDrainsThrough(VirtualTableScenario scn) {
        int lostBefore = scn.GetLSLostPileCount();
        scn.DSForceDrainAt(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(1, scn.GetLSLostPileCount() - lostBefore);
    }

    /**
     * In Dark's next turn Vader battles the Rebel Trooper at the Hutt Trade Route; Dark draws one battle destiny and
     * Light cancels it with its second copy of Chewbacca (its only card in hand).
     */
    static void lightCancelsBattleDestiny(VirtualTableScenario scn) {
        var route = scn.GetLSCard("route");
        scn.MoveCardsToLSHand(scn.GetLSCard("chewie3"));
        scn.MoveCardsToLocation(route, scn.GetDSCard("vader"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.PrepareDSDestiny(3);
        scn.DSInitiateBattle(route);
        scn.PassWeaponsSegmentActions();
        scn.PassAllResponsesUntil("Do you want to draw 1 battle destiny?");
        scn.DSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.LSExpectDecision("for battle destiny");
        scn.LSChooseAction("Cancel battle destiny");
        // Vader (power 6, no destiny) against a Rebel Trooper (power 1): Light lost the battle.
        scn.PassAllResponsesUntil("Choose Force to lose or a card from battle to forfeit");
        assertEquals(Zone.STACKED, scn.GetLSCard("chewie3").getZone());
    }

    /**
     * Dark takes {@code copy} of Bib Fortuna into hand; in Light's next control phase Light drains at Mos Espa and Dark
     * cancels it by placing that copy (its only card in hand) on the objective.
     */
    static void darkCancelsDrain(VirtualTableScenario scn, String copy) {
        scn.MoveCardsToDSHand(scn.GetDSCard(copy));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(scn.GetLSStartingLocation());
        scn.DSExpectDecision("Force drain initiated");
        scn.DSChooseAction("Cancel Force drain");
        scn.PassAllResponses();
        assertEquals(Zone.STACKED, scn.GetDSCard(copy).getZone());
        assertEquals(0, scn.GetDSHandCount());
    }

    /** In Light's next turn Light drains 1 at Mos Espa; Dark has no copy of Bib Fortuna and loses 1 Force. */
    static void lightDrainsThrough(VirtualTableScenario scn) {
        scn.SkipToLSTurn(Phase.CONTROL);
        int lostBefore = scn.GetDSLostPileCount();
        scn.LSForceDrainAt(scn.GetLSStartingLocation());
        scn.PassAllResponses();
        scn.DSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSLostPileCount() - lostBefore);
    }
}
