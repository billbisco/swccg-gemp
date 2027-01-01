package com.gempukku.swccgo.cards.set1116.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1116_059_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("tatooine", "1_127");
                }},
                new HashMap<>() {{
                    put("onyx", "1116_59");
                    put("defense", "1115_52");
                    put("shield", "13_51");
                    put("missiles", "9_177");
                    put("cannon", "9_181");
                    put("saber", "1_324");
                }},
                30, 30,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void Onyx2VStatsAndIconsMatchPrintedCard() {
        var scn = GetScenario();
        var bp = scn.GetDSCard("onyx").getBlueprint();
        assertEquals("Onyx 2", bp.getTitle());
        assertTrue(bp.hasVirtualSuffix());
        assertEquals(Side.DARK, bp.getSide());
        assertEquals(Uniqueness.UNIQUE, bp.getUniqueness());
        assertEquals(2, bp.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.STARFIGHTER, bp.getCardSubtype());
        assertEquals(4, bp.getPower(), scn.epsilon);
        assertEquals(4, bp.getManeuver(), scn.epsilon);
        assertEquals(3, bp.getHyperspeed(), scn.epsilon);
        assertEquals(2, bp.getDeployCost(), scn.epsilon);
        assertEquals(4, bp.getForfeit(), scn.epsilon);
        scn.BlueprintModelTypeCheck(bp, new ArrayList<>() {{
                    add(ModelType.TIE_DEFENDER);
                }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_16, bp.getExpansionSet());
        assertEquals(Rarity.V, bp.getRarity());
        scn.BlueprintCardTypeCheck(bp, new ArrayList<>() {{
            add(CardType.STARSHIP);
        }});
        scn.BlueprintIconCheck(bp, new ArrayList<>() {{
            add(Icon.STARSHIP);
            add(Icon.PILOT);
            add(Icon.NAV_COMPUTER);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(bp, new ArrayList<Keyword>() {{
            add(Keyword.HEROIC);
            add(Keyword.ONYX_SQUADRON);
        }});
    }

    /** True if the shown card may be chosen (a Reserve Deck search shows every card, legal or not). */
    private boolean canSelect(VirtualTableScenario scn, PhysicalCardImpl card) {
        int index = scn.DSGetBPChoices().indexOf(card.getBlueprintId(true));
        return index >= 0 && Boolean.parseBoolean(scn.DSGetADParamAsList("selectable").get(index));
    }

    private static final String SHIELD = "Play a Defensive Shield";
    private static final String WEAPON = "Deploy a non-cannon weapon on this starship";

    /** Deploys Onyx 2 with a shield, two starship weapons and a lightsaber under Knowledge And Defense. */
    private VirtualTableScenario deployOnyx2() {
        var scn = GetScenario();
        var defense = scn.GetDSCard("defense");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToDSSideOfTable(defense);
        scn.StackCardsFaceDownOn(defense, scn.GetDSCard("shield"), scn.GetDSCard("missiles"), scn.GetDSCard("cannon"), scn.GetDSCard("saber"));
        scn.MoveCardsToDSHand(scn.GetDSCard("onyx"));
        scn.DSActivateForceCheat(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("onyx"));
        scn.DSChooseCard(scn.GetLSCard("tatooine"));
        for (int i = 0; i < 6 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(scn.GetDSCard("onyx"), SHIELD)); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("onyx"), SHIELD));
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("onyx"), WEAPON));
        return scn;
    }

    private void deployWeapon(VirtualTableScenario scn) {
        int before = scn.GetDSForcePileCount();
        scn.DSUseCardAction(scn.GetDSCard("onyx"), WEAPON);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("onyx"), scn.GetDSCard("missiles")));
        assertTrue(scn.GetDSForcePileCount() < before);
    }

    @Test
    public void Onyx2VMayPlayShieldAndDeployNonCannonWeaponFromUnderStartingEffect() {
        var scn = deployOnyx2();
        scn.DSUseCardAction(scn.GetDSCard("onyx"), SHIELD);
        scn.DSChooseCard(scn.GetDSCard("shield"));
        for (int i = 0; i < 6 && !(scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(scn.GetDSCard("onyx"), WEAPON)); i++) {
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetDSCard("shield"));
        deployWeapon(scn);
    }

    @Test
    public void Onyx2VMayDeployWeaponWithoutPlayingShield() {
        var scn = deployOnyx2();
        deployWeapon(scn);
        assertTrue(scn.IsStackedOn(scn.GetDSCard("defense"), scn.GetDSCard("shield")));
    }

    @Test
    public void Onyx2VMayDeclineBoth() {
        var scn = deployOnyx2();
        scn.PassAllResponses();
        assertAtLocation(scn.GetLSCard("tatooine"), scn.GetDSCard("onyx"));
        assertTrue(scn.IsStackedOn(scn.GetDSCard("defense"), scn.GetDSCard("shield")));
        assertTrue(scn.IsStackedOn(scn.GetDSCard("defense"), scn.GetDSCard("missiles")));
        assertTrue(scn.AwaitingLSDeployPhaseActions());
    }

    @Test
    public void Onyx2VPermanentPilotProvidesAbilityOfTwo() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("tatooine"));
        scn.MoveCardsToLocation(scn.GetLSCard("tatooine"), scn.GetDSCard("onyx"));
        assertEquals(2, scn.GetDSAbilityAtLocation(scn.GetLSCard("tatooine")));
    }
}
