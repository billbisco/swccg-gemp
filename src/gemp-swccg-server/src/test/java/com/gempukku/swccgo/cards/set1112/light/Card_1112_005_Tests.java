package com.gempukku.swccgo.cards.set1112.light;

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
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1112_005_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("training", "1112_5");
                    put("oldEffect", "8_36");
                    put("set3Interrupt", "1103_2");
                    put("tremor", "1103_1");
                    put("ben", "7_4");
                    put("obi", "1_10");
                    put("echo", "3_6");
                    put("alien", "8_12");
                    put("jedi", "9_24");
                    put("solo", "8_15");
                    put("lando", "112_3");
                    put("leia", "8_8");
                    put("threepio", "1_5");
                }},
                new HashMap<>() {{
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
    public void StatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("training").getBlueprint();
        assertEquals("Commando Training", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.EFFECT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_12, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void Gameplay() {
        var scn = GetScenario();
        var card = scn.GetLSCard("training");
        scn.StartGame();
        scn.MoveCardsToLSHand(card);
        assertEquals("Commando Training", card.getTitle());
        assertTrue(card.getBlueprint().hasVirtualSuffix());
    }

    @Test
    public void CommandoTrainingDeploysAVirtualSet3EffectFromReserveDeck() {
        var scn = GetScenario();
        var training = scn.GetLSCard("training");
        var tremor = scn.GetLSCard("tremor");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(training);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(tremor);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("oldEffect"), scn.GetLSCard("set3Interrupt"));
        assertTrue(scn.LSCardActionAvailable(training, "Deploy a Virtual Set 3 Effect"));
        scn.LSUseCardAction(training, "Deploy a Virtual Set 3 Effect");
        scn.PassAllResponses();
        assertEquals(List.of("true"), scn.LSGetADParamAsList("selectable").stream().filter("true"::equals).toList());
        scn.LSChooseCard(tremor);
        scn.PassAllResponses();
        assertEquals(Zone.SIDE_OF_TABLE, tremor.getZone());
        scn.SkipToLSTurn(Phase.DEPLOY);
        assertFalse(scn.LSCardActionAvailable(training, "Deploy a Virtual Set 3 Effect"));
    }

    private float costAt(VirtualTableScenario scn, PhysicalCardImpl card, PhysicalCardImpl site) {
        return scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), card, card, site,
                false, null, false, 0, null, false);
    }

    @Test
    public void CommandoTrainingMakesBenKenobiDeployPlusOne() {
        var scn = GetScenario();
        var ben = scn.GetLSCard("ben");
        var obi = scn.GetLSCard("obi");
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        float benCost = costAt(scn, ben, site);
        float obiCost = costAt(scn, obi, site);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("training"));
        assertEquals(benCost + 1, costAt(scn, ben, site), scn.epsilon);
        assertEquals(obiCost, costAt(scn, obi, site), scn.epsilon);
    }

    @Test
    public void CommandoTrainingLetsYourRebelsButNotAliensIgnoreLocationDeploymentRestrictions() {
        for (boolean training : List.of(false, true)) {
            var scn = GetScenario();
            var echo = scn.GetLSCard("echo");
            var alien = scn.GetLSCard("alien");
            var site = scn.GetLSStartingLocation();
            scn.StartGame();
            if (training)
                scn.MoveCardsToLSSideOfTable(scn.GetLSCard("training"));
            scn.MoveCardsToLocation(site, scn.GetLSCard("threepio"), scn.GetLSCard("solo"));
            scn.MoveCardsToLSHand(echo, alien);
            scn.SkipToLSTurn(Phase.DEPLOY);
            scn.EnsureLSForcePile(8);
            assertEquals(training, scn.LSCardPlayAvailable(echo));
            assertFalse(scn.LSCardPlayAvailable(alien));
        }
    }

    @Test
    public void CommandoTrainingIgnoresPowerMinusOneInTheirGameText() {
        var scn = GetScenario();
        var echo = scn.GetLSCard("echo");
        var training = scn.GetLSCard("training");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), echo);
        assertEquals(1, scn.GetPower(echo));
        scn.MoveCardsToLSSideOfTable(training);
        assertEquals(2, scn.GetPower(echo));
        scn.MoveCardsToTopOfLSLostPile(training);
        assertEquals(1, scn.GetPower(echo));
    }

    @Test
    public void CommandoTrainingAppliesOnlyEndorDeploymentModifiersAnywhere() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        var solo = scn.GetLSCard("solo");
        var leia = scn.GetLSCard("leia");
        var lando = scn.GetLSCard("lando");
        var jedi = scn.GetLSCard("jedi");
        scn.StartGame();
        for (var card : List.of(solo, leia, lando, jedi))
            assertEquals(card.getBlueprint().getDeployCost(), costAt(scn, card, site), scn.epsilon);
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("training"));
        assertEquals(solo.getBlueprint().getDeployCost() - 2, costAt(scn, solo, site), scn.epsilon);
        assertEquals(leia.getBlueprint().getDeployCost() - 3, costAt(scn, leia, site), scn.epsilon);
        // Lando deploys -2 on Tatooine, which is not an Endor deployment modifier
        assertEquals(lando.getBlueprint().getDeployCost(), costAt(scn, lando, site), scn.epsilon);
        assertEquals(lando.getBlueprint().getDeployCost() - 2, costAt(scn, lando, scn.GetDSStartingLocation()), scn.epsilon);
        // [Death Star II] Jedi are excepted
        assertEquals(jedi.getBlueprint().getDeployCost(), costAt(scn, jedi, site), scn.epsilon);
    }
}
