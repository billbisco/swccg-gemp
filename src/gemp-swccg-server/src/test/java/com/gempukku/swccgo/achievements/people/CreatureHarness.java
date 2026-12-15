package com.gempukku.swccgo.achievements.people;

import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;

import static org.junit.Assert.assertEquals;

/**
 * Creatures eating characters and characters defeating creatures, through the creatures' own attacks and the
 * location's "Initiate attack on creature" action.
 * <ul>
 *   <li>Vine Snake (Dark 4_113, Light 4_007), a parasite on its host: each move phase draw destiny; destiny &gt; host's
 *   ability adds 1 to X; host is power -X and eaten at power 0. The snake starts attached to its host.</li>
 *   <li>Rancor (6_139): ferocity 8 + destiny. Sarlacc (7_214): ferocity 4 + destiny, at the Great Pit Of Carkoon;
 *   what it eats is placed out of play. Krayt Dragon (7_211): ferocity 6 + two destiny. All three are Dark.</li>
 *   <li>Light's attackers: Obi-Wan Kenobi (power 5), Chewbacca (power 6), Luke Skywalker (power 3).</li>
 * </ul>
 * Victims: Rebel Trooper (Light, power 1, ability 1) and Stormtrooper (Dark, power 1, ability 1).
 */
final class CreatureHarness {
    private CreatureHarness() {
    }

    static VirtualTableScenario table() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("trooper", "1_028");
                    put("obiwan", "1_021");
                    put("chewie", "2_003");
                    put("luke", "1_019");
                    put("snake", "4_007");
                }},
                new HashMap<>() {{
                    put("stormtrooper", "1_194");
                    put("snake", "4_113");
                    put("rancor", "6_139");
                    put("sarlacc", "7_214");
                    put("dragon", "7_211");
                    put("desert", "6_169");
                    put("pit", "6_170");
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

    /** Dark's Vine Snake on {@code host} at Tatooine: Desert; Dark draws its move-phase destiny. */
    static void darkVineSnake(VirtualTableScenario scn, PhysicalCardImpl host, int destiny) {
        var desert = scn.GetDSCard("desert");
        var snake = scn.GetDSCard("snake");
        scn.MoveLocationToTable(desert);
        scn.MoveCardsToLocation(desert, host);
        scn.AttachCardsTo(host, snake);
        scn.SkipToPhase(Phase.MOVE);
        assertEquals(1, scn.GetAbility(host));
        scn.PrepareDSDestiny(destiny);

        scn.DSUseCardAction(snake, "Draw destiny");
        // Light passes the draw; the snake eats its host at power 0.
        scn.PassAllResponses();
    }

    /** Light's Vine Snake on {@code host} at Tatooine: Desert; Light draws its move-phase destiny. */
    static void lightVineSnake(VirtualTableScenario scn, PhysicalCardImpl host, int destiny) {
        var desert = scn.GetDSCard("desert");
        var snake = scn.GetLSCard("snake");
        scn.MoveLocationToTable(desert);
        scn.MoveCardsToLocation(desert, host);
        scn.AttachCardsTo(host, snake);
        scn.SkipToLSTurn(Phase.MOVE);
        assertEquals(1, scn.GetAbility(host));
        scn.PrepareLSDestiny(destiny);

        scn.LSUseCardAction(snake, "Draw destiny");
        scn.PassAllResponses();
    }

    /** Dark's Rancor attacks the Light trooper at Tatooine: Desert in Dark's battle phase. */
    static void rancorAttacksTrooper(VirtualTableScenario scn, int destiny) {
        var desert = scn.GetDSCard("desert");
        scn.MoveLocationToTable(desert);
        scn.MoveCardsToLocation(desert, scn.GetDSCard("rancor"), scn.GetLSCard("trooper"));
        creatureAttacks(scn, scn.GetDSCard("rancor"), destiny);
    }

    /** Dark's Sarlacc attacks the Light trooper at the Great Pit Of Carkoon in Dark's battle phase. */
    static void sarlaccAttacksTrooper(VirtualTableScenario scn, int destiny) {
        var pit = scn.GetDSCard("pit");
        scn.MoveLocationToTable(pit);
        scn.MoveCardsToLocation(pit, scn.GetDSCard("sarlacc"), scn.GetLSCard("trooper"));
        creatureAttacks(scn, scn.GetDSCard("sarlacc"), destiny);
    }

    /** Dark's Sarlacc attacks Dark's own Stormtrooper at the Great Pit Of Carkoon in Dark's battle phase. */
    static void sarlaccAttacksStormtrooper(VirtualTableScenario scn, int destiny) {
        var pit = scn.GetDSCard("pit");
        scn.MoveLocationToTable(pit);
        scn.MoveCardsToLocation(pit, scn.GetDSCard("sarlacc"), scn.GetDSCard("stormtrooper"));
        creatureAttacks(scn, scn.GetDSCard("sarlacc"), destiny);
    }

    private static void creatureAttacks(VirtualTableScenario scn, PhysicalCardImpl creature, int destiny) {
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(creature, "Initiate attack");
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        // Ferocity destiny, the defeat, the eat and the loss each open a response window.
        scn.PassAllResponsesUntil("Choose Battle action");
    }

    /**
     * Light attacks Dark's {@code creatureKey} at Tatooine: Desert in Light's battle phase with {@code attackers}.
     * Light draws one attack destiny ({@code lightDestiny}); Dark's ferocity destinies come from {@code darkDestinies}.
     */
    static void lightAttacks(VirtualTableScenario scn, String creatureKey, int lightDestiny, int[] darkDestinies, PhysicalCardImpl... attackers) {
        var desert = scn.GetDSCard("desert");
        scn.MoveLocationToTable(desert);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToLocation(desert, scn.GetDSCard(creatureKey));
        scn.MoveCardsToLocation(desert, attackers);
        scn.SkipToPhase(Phase.BATTLE);
        for (int destiny : darkDestinies)
            scn.PrepareDSDestiny(destiny);
        scn.PrepareLSDestiny(lightDestiny);

        scn.LSUseCardAction(desert, "Initiate attack on creature");
        scn.PassAllResponses();
        scn.PassWeaponsSegmentActions();
        scn.LSExpectDecision("Do you want to draw 1 destiny?");
        scn.LSChooseYes();
        scn.PassAllResponsesUntil("Choose Battle action");
    }
}
