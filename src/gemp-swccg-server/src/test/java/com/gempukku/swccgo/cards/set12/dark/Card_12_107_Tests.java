package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_12_107_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("bay", "1_129");
                    put("trooper", "1_28");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("grotto", "12_107");
                    put("ownBay", "12_177");
                    put("trooperDS", "1_194");
                    put("blizzard", "3_154");
                    put("victory", "2_155");
                    put("carida", "8_156");
                }},
                20, 20,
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
    public void GrottoWerribeeStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("grotto").getBlueprint();

        assertEquals("Grotto Werribee", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(1, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PILOT);
            add(Icon.EPISODE_I);
            add(Icon.CORUSCANT);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.INFORMATION_BROKER);
        }});
    }

    /** Grotto in hand, with both docking bays on table. */
    private VirtualTableScenario GetBayScenario() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("bay"));
        scn.MoveLocationToTable(scn.GetDSCard("ownBay"));
        return scn;
    }

    private int ForceUsedToDeploy(VirtualTableScenario scn, PhysicalCardImpl site) {
        scn.MoveCardsToDSHand(scn.GetDSCard("grotto"));
        scn.EnsureDSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(scn.GetDSCard("grotto"), site);
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void GrottoWerribeeDeploysMinusOneToAnyDockingBay() {
        var opponents = GetBayScenario();
        assertEquals(3, ForceUsedToDeploy(opponents, opponents.GetLSCard("bay")));
        var own = GetBayScenario();
        assertEquals(3, ForceUsedToDeploy(own, own.GetDSCard("ownBay")));
        var elsewhere = GetBayScenario();
        assertEquals(4, ForceUsedToDeploy(elsewhere, elsewhere.GetDSStartingLocation()));
    }

    @Test
    public void GrottoWerribeeAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("carida"));
        scn.MoveCardsToLocation(scn.GetDSCard("carida"), scn.GetDSCard("victory"));
        assertEquals(6, scn.game().getModifiersQuerying().getPower(scn.gameState(), scn.GetDSCard("victory")), scn.epsilon);
        scn.BoardAsPilot(scn.GetDSCard("victory"), scn.GetDSCard("grotto"));
        assertEquals(8, scn.game().getModifiersQuerying().getPower(scn.gameState(), scn.GetDSCard("victory")), scn.epsilon);
    }

    private int ForceDrainAt(boolean opponentsBay) {
        var scn = GetBayScenario();
        var site = opponentsBay ? scn.GetLSCard("bay") : scn.GetDSCard("ownBay");
        scn.MoveCardsToLocation(site, scn.GetDSCard("grotto"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(site);
        scn.PassForceDrainStartResponses();
        return scn.GetForceDrainTotal() - scn.GetLSIconsOnLocation(site);
    }

    @Test
    public void GrottoWerribeeAddsTwoToForceDrainOnlyAtOpponentsDockingBay() {
        assertEquals(2, ForceDrainAt(true));
        assertEquals(0, ForceDrainAt(false));
    }

    @Test
    public void GrottoWerribeeMakesYourVehiclesAndOtherCharactersImmuneAtOpponentsDockingBay() {
        //test1: his other characters and vehicles there
        //test2: not himself or the opponent's character
        //test3: none at your own docking bay
        for (boolean opponentsBay : new boolean[]{true, false}) {
            var scn = GetBayScenario();
            var site = opponentsBay ? scn.GetLSCard("bay") : scn.GetDSCard("ownBay");
            scn.MoveCardsToLocation(site, scn.GetDSCard("grotto"), scn.GetDSCard("trooperDS"), scn.GetDSCard("blizzard"), scn.GetLSCard("trooper"));
            scn.SkipToPhase(Phase.CONTROL);
            var query = scn.game().getModifiersQuerying();
            assertEquals(opponentsBay ? 4 : 0, query.getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("trooperDS")), scn.epsilon); //test1 //test3
            assertEquals(0, query.getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("grotto")), scn.epsilon); //test2
            assertEquals(0, query.getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("trooper")), scn.epsilon);
        }
    }
}
