package com.gempukku.swccgo.cards.set12.light;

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
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_12_041_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("plan", "12_41");
                    put("luke", "1_19");
                    put("xwing", "1_146");
                    put("ls_tatooine", "1_127");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("presence", "1_240");
                    put("stormtrooper", "1_194");
                    put("tie", "1_304");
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
    public void BattlePlanAndDrawTheirFireStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("plan").getBlueprint();

        assertEquals("Battle Plan & Draw Their Fire", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void BattlePlanAndDrawTheirFireLetsOnlyYouInitiateBattlesForFree() {
        var scn = GetScenario();
        var plan = scn.GetLSCard("plan");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, luke, vader);
        scn.MoveCardsToLSHand(plan);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(plan);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, plan);
        scn.SkipToPhase(Phase.BATTLE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(site, "Initiate battle for free");
        scn.PassAllResponses();
        assertTrue(scn.IsActiveBattle());
        assertEquals(force, scn.GetLSForcePileCount());

        var scn2 = GetScenario();
        scn2.StartGame();
        scn2.MoveCardsToLocation(scn2.GetDSStartingLocation(), scn2.GetLSCard("luke"), scn2.GetDSCard("vader"));
        scn2.MoveCardsToLSSideOfTable(scn2.GetLSCard("plan"));
        scn2.SkipToDSTurn(Phase.BATTLE);
        int dsForce = scn2.GetDSForcePileCount();
        assertFalse(scn2.DSCardActionAvailable(scn2.GetDSStartingLocation(), "for free"));
        scn2.DSInitiateBattle(scn2.GetDSStartingLocation());
        scn2.PassAllResponses();
        assertEquals(dsForce - 1, scn2.GetDSForcePileCount());
    }

    private int forceUsedToDrain(VirtualTableScenario scn, boolean withBattlegroundSystem) {
        var plan = scn.GetLSCard("plan");
        var luke = scn.GetLSCard("luke");
        var xwing = scn.GetLSCard("xwing");
        var ls_tatooine = scn.GetLSCard("ls_tatooine");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(ls_tatooine);
        scn.MoveCardsToLSSideOfTable(plan);
        scn.MoveCardsToLocation(site, luke);
        if (withBattlegroundSystem) {
            scn.MoveCardsToLocation(ls_tatooine, xwing);
        }
        scn.LSActivateForceCheat(3);
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSForceDrainAt(site);
        scn.PassAllResponses();
        return force - scn.GetLSForcePileCount();
    }

    @Test
    public void BattlePlanAndDrawTheirFireMakesForceDrainsCostThreeUnlessPlayerOccupiesBattlegroundSiteAndSystem() {
        var scn = GetScenario();
        assertEquals(3, forceUsedToDrain(scn, false));
        assertEquals(0, forceUsedToDrain(GetScenario(), true));
    }

    @Test
    public void BattlePlanAndDrawTheirFireMakesOpponentsForceDrainsCostThreeToo() {
        var scn = GetScenario();
        var plan = scn.GetLSCard("plan");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(plan);
        scn.MoveCardsToLocation(site, vader);
        scn.DSActivateForceCheat(3);
        scn.SkipToDSTurn(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSForceDrainAt(site);
        scn.PassAllResponses();
        assertEquals(force - 3, scn.GetDSForcePileCount());
    }

    private int forceUsedForInterruptDuringBattle(VirtualTableScenario scn, boolean lightSideInitiates) {
        var plan = scn.GetLSCard("plan");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var presence = scn.GetDSCard("presence");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(plan);
        scn.MoveCardsToLocation(site, luke, vader, stormtrooper);
        scn.MoveCardsToDSHand(presence);
        scn.DSActivateForceCheat(3);
        scn.StartBattleAndSkipToWeaponsSegment(lightSideInitiates ? VirtualTableScenario.LS : VirtualTableScenario.DS, site);
        if (lightSideInitiates) {
            scn.LSPass();
        }
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(presence);
        scn.DSChooseCard(vader);
        scn.PassAllResponses();
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void BattlePlanAndDrawTheirFireMakesOpponentUseOneForceForEachInterruptInBattleYouInitiate() {
        var scn = GetScenario();
        assertEquals(1, forceUsedForInterruptDuringBattle(scn, true) - forceUsedForInterruptDuringBattle(GetScenario(), false));
    }
}
