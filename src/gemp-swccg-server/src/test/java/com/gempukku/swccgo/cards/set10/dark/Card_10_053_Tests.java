package com.gempukku.swccgo.cards.set10.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

import static org.junit.Assert.assertEquals;

public class Card_10_053_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("vigo", "10_53");
                    put("vigo2", "10_53");
                    put("xizor", "10_45");
                    put("black2", "1_299");
                    put("bay", "12_166");
                    put("desert", "1_293");
                    put("trooper", "1_194");
                    put("dantooine", "1_282");
                }},
                10, 10,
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
    public void VigoStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("vigo").getBlueprint();

        assertEquals("Vigo", card.getTitle());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        assertEquals("One of Xizor's hand-picked lieutenants. Ascended as Black Sun agent from gangster to manager. Earned title of Vigo, from old Tionese for 'nephew.'", card.getLore());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.REFLECTIONS_II);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GANGSTER);
            add(Keyword.BLACK_SUN_AGENT);
        }});
        assertEquals(ExpansionSet.REFLECTIONS_II, card.getExpansionSet());
        assertEquals(Rarity.PM, card.getRarity());
    }

    @Test
    public void VigoDeploysForFreeOnCoruscantOnly() {
        var scn = GetScenario();
        var vigo = scn.GetDSCard("vigo");
        var vigo2 = scn.GetDSCard("vigo2");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("bay"));
        scn.MoveCardsToDSHand(vigo, vigo2);
        scn.DSActivateForceCheat(5);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(vigo, scn.GetDSCard("bay"));
        assertEquals(force, scn.GetDSForcePileCount());
        scn.LSPass();
        scn.DSDeployCardAndPassResponses(vigo2, scn.GetDSStartingLocation());
        assertEquals(force - 3, scn.GetDSForcePileCount());
    }

    @Test
    public void VigoAddsTwoToPowerOfAnythingHePilots() {
        var scn = GetScenario();
        var black2 = scn.GetDSCard("black2");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("dantooine"));
        scn.MoveCardsToLocation(scn.GetDSCard("dantooine"), black2);
        scn.BoardAsPilot(black2, scn.GetDSCard("vigo"));
        assertEquals(3, scn.GetPower(black2));
    }

    @Test
    public void VigoAddsTwoToForfeitWhenPresentWithXizorOrAnotherVigo() {
        var scn = GetScenario();
        var vigo = scn.GetDSCard("vigo");
        var vigo2 = scn.GetDSCard("vigo2");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, vigo, scn.GetDSCard("trooper"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), vigo2);
        assertEquals(4, scn.GetForfeit(vigo));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("xizor"));
        assertEquals(4, scn.GetForfeit(vigo));
        assertEquals(6, scn.GetForfeit(vigo2));
        scn.MoveCardsToLocation(site, vigo2);
        assertEquals(6, scn.GetForfeit(vigo));
        assertEquals(6, scn.GetForfeit(vigo2));
    }

    private int forceDrainAt(String siteName, boolean vengeance) {
        var scn = GetScenario();
        scn.StartGame();
        var site = siteName.equals("start") ? scn.GetDSStartingLocation() : scn.GetDSCard(siteName);
        if(!siteName.equals("start"))
            scn.MoveLocationToTable(site);
        if(vengeance) {
            var objective = (PhysicalCardImpl) scn.gameState().createPhysicalCard(scn.DS, VirtualTableScenario._cardLibrary, "10_29");
            scn.gameState().addCardToZone(objective, Zone.HAND, scn.DS, true, false, false);
            scn.MoveCardsToDSSideOfTable(objective);
            objective.setObjectiveDeploymentComplete(true);
            scn.gameState().flipCard(scn.game(), objective, true);
        }
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetDSCard("xizor"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("vigo"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(site);
        scn.PassForceDrainStartResponses();
        return scn.GetForceDrainTotal();
    }

    @Test
    public void VigoAddsOneToForceDrainOnlyWithVengeanceOfTheDarkPrinceOnTable() {
        assertEquals(forceDrainAt("start", false) + 1, forceDrainAt("start", true));
    }

    @Test
    public void VigoDoesNotAddToForceDrainOnCoruscant() {
        assertEquals(forceDrainAt("bay", false), forceDrainAt("bay", true));
    }
}
