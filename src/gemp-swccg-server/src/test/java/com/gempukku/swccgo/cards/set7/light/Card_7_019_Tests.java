package com.gempukku.swccgo.cards.set7.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_7_019_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("grondorn", "7_19");
                    put("sentry", "1_68");
                    put("sentry2", "1_68");
                    put("jungle", "1_137");
                    put("ruins", "2_68");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("vader", "1_168");
                }},
                40, 40,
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
    public void GrondornMuseStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("grondorn").getBlueprint();

        assertEquals("Grondorn Muse", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.WARRIOR);
            add(Icon.SPECIAL_EDITION);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MUSICIAN);
        }});
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    @Test
    public void GrondornMuseIsPowerMinusOneWhenNotOnYavin4() {
        var scn = GetScenario();
        var grondorn = scn.GetLSCard("grondorn");
        var jungle = scn.GetLSCard("jungle");

        scn.StartGame();
        scn.MoveLocationToTable(jungle);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), grondorn);
        assertEquals(1, scn.GetPower(grondorn));
        scn.MoveCardsToLocation(jungle, grondorn);
        assertEquals(2, scn.GetPower(grondorn));
    }

    @Test
    public void GrondornMuseLetsTwoYavinSentriesDeployFreeWhileOnYavin4() {
        var scn = GetScenario();
        var grondorn = scn.GetLSCard("grondorn");
        var sentry = scn.GetLSCard("sentry");
        var sentry2 = scn.GetLSCard("sentry2");
        var jungle = scn.GetLSCard("jungle");
        var ruins = scn.GetLSCard("ruins");

        scn.StartGame();
        scn.MoveLocationToTable(jungle);
        scn.MoveLocationToTable(ruins);
        scn.MoveCardsToLocation(jungle, grondorn);
        scn.MoveCardsToLSHand(sentry, sentry2);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(sentry);
        scn.LSChooseCard(jungle);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(jungle, sentry));
        assertEquals(force, scn.GetLSForcePileCount());
        scn.DSPass();
        assertTrue(scn.LSCardPlayAvailable(sentry2));
        assertTrue(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), sentry, Title.Alter));
    }

    @Test
    public void GrondornMuseElsewhereLeavesYavinSentryUniqueAtFullCost() {
        var scn = GetScenario();
        var grondorn = scn.GetLSCard("grondorn");
        var sentry = scn.GetLSCard("sentry");
        var sentry2 = scn.GetLSCard("sentry2");
        var jungle = scn.GetLSCard("jungle");

        scn.StartGame();
        scn.MoveLocationToTable(jungle);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), grondorn);
        scn.MoveCardsToLSHand(sentry, sentry2);
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(sentry);
        scn.LSChooseCard(jungle);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(jungle, sentry));
        assertEquals(force - 2, scn.GetLSForcePileCount());
        assertFalse(scn.game().getModifiersQuerying().isImmuneToCardTitle(scn.gameState(), sentry, Title.Alter));
        scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(sentry2)); //unique
    }

    @Test
    public void GrondornMuseMakesYavinSentryApplyAllThreeModifiersDoubled() {
        var scn = GetScenario();
        var grondorn = scn.GetLSCard("grondorn");
        var sentry = scn.GetLSCard("sentry");
        var jungle = scn.GetLSCard("jungle");
        var trooper = scn.GetDSCard("trooper");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveLocationToTable(jungle);
        scn.MoveCardsToLocation(jungle, grondorn);
        scn.MoveCardsToLSHand(sentry);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(sentry);
        scn.LSChooseCard(jungle);
        scn.PassAllResponses();
        scn.MoveCardsToLocation(jungle, trooper);
        scn.MoveCardsToDSHand(vader);
        scn.DSActivateForceCheat(12);
        scn.SkipToDSTurn(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCardAndPassResponses(vader, jungle);
        assertEquals(force - 8, scn.GetDSForcePileCount()); //6 printed, +1 doubled

        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(jungle);
        assertEquals(scn.GetPower(grondorn) + 2, scn.GetLSTotalPower()); //+1 doubled
        assertEquals(1, scn.GetDSBattleDestinyCount()); //Vader's ability 6 meets the raised requirement of 6
    }
}
