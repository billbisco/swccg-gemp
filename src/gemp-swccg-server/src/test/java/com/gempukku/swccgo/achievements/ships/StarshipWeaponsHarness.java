package com.gempukku.swccgo.achievements.ships;

import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import java.util.HashMap;
import java.util.Map;

/**
 * Starship weapons fired in a space battle at Tatooine.
 * Light: Corellian Corvette (armor 4), Y-wing with SW-4 Ion Cannon, Millennium Falcon with Han and Quad Laser Cannon.
 * Dark: Devastator (armor 6) with Ion Cannon, TIE Advanced x1 with Enhanced TIE Laser Cannon.
 * The test puts the ships it needs at Tatooine and attaches the weapon it fires.
 */
final class StarshipWeaponsHarness {
    private StarshipWeaponsHarness() {
    }

    static VirtualTableScenario ready() {
        var scn = new VirtualTableScenario(
                new HashMap<>(Map.of("corvette", "1_140", "ywing", "1_147", "sw4", "2_081",
                        "falcon", "1_143", "han", "1_011", "quad", "1_159")),
                new HashMap<>(Map.of("tatooine", "1_289", "devastator", "1_301", "ion", "1_318",
                        "tie", "1_303", "tieCannon", "2_158")),
                20,
                20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("tatooine"));
        return scn;
    }

    /** Puts the ships at Tatooine and the weapon on the first ship. */
    static void place(VirtualTableScenario scn, PhysicalCardImpl firing, PhysicalCardImpl weapon, PhysicalCardImpl target) {
        scn.MoveCardsToLocation(scn.GetDSCard("tatooine"), firing, target);
        scn.AttachCardsTo(firing, weapon);
    }

    /** Light starts a battle at Tatooine and fires {@code weapon} at {@code target}, drawing {@code destiny}. */
    static void lightFires(VirtualTableScenario scn, PhysicalCardImpl weapon, PhysicalCardImpl target, int destiny) {
        scn.LSActivateForceCheat(4);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("tatooine"));
        scn.PrepareLSDestiny(destiny);
        scn.LSUseCardAction(weapon, "Fire");
        scn.LSChooseCard(target);
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
    }

    /** Dark starts a battle at Tatooine and fires {@code weapon} at {@code target}, drawing {@code destiny}. */
    static void darkFires(VirtualTableScenario scn, PhysicalCardImpl weapon, PhysicalCardImpl target, int destiny) {
        scn.DSActivateForceCheat(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSCard("tatooine"));
        scn.PrepareDSDestiny(destiny);
        scn.DSUseCardAction(weapon, "Fire");
        scn.DSChooseCard(target);
        scn.PassWeaponFireWithDestinyDraw();
        scn.PassAllResponses();
    }
}
