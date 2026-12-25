package com.gempukku.swccgo.cards.set3.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_3_029_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("backpack", "3_29");
                    put("trooper", "1_28");
                    put("luke", "1_19");
                    put("blaster", "1_153");
                    put("blasterTwo", "1_153");
                }},
                new HashMap<>() {{
                    put("stormtrooper", "1_194");
                    put("warRoom", "1_287");
                    put("vader", "1_168");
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
    public void EchoTrooperBackpackStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("backpack").getBlueprint();

        assertEquals("Echo Trooper Backpack", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.DEVICE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    @Test
    public void EchoTrooperBackpackDeploysOnlyOnYourTrooper() {
        var scn = GetScenario();
        var site = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("trooper"), scn.GetLSCard("luke"), scn.GetDSCard("stormtrooper"));
        scn.MoveCardsToLSHand(scn.GetLSCard("backpack"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("backpack"));
        assertTrue(scn.LSHasCardChoicesNotAvailable(scn.GetLSCard("luke"), scn.GetDSCard("stormtrooper")));
        scn.LSChooseCard(scn.GetLSCard("trooper"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("trooper"), scn.GetLSCard("backpack")));
    }

    @Test
    public void EchoTrooperBackpackMakesTrooperImmuneToAttritionLessThanThreeOnlyAtPlanetSite() {
        var scn = GetScenario();
        var trooper = scn.GetLSCard("trooper");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("warRoom"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), trooper);
        scn.AttachCardsTo(trooper, scn.GetLSCard("backpack"));
        var query = scn.game().getModifiersQuerying();
        assertEquals(3, query.getImmunityToAttritionLessThan(scn.gameState(), trooper), scn.epsilon);
        scn.MoveCardsToLocation(scn.GetDSCard("warRoom"), trooper);
        assertEquals(0, query.getImmunityToAttritionLessThan(scn.gameState(), trooper), scn.epsilon);
    }

    @Test
    public void EchoTrooperBackpackLetsTrooperUseMoreThanOneWeapon() {
        for (boolean backpack : new boolean[]{true, false}) {
            var scn = GetScenario();
            var site = scn.GetLSStartingLocation();
            var trooper = scn.GetLSCard("trooper");
            scn.StartGame();
            scn.MoveCardsToLocation(site, trooper, scn.GetLSCard("luke"), scn.GetDSCard("vader"));
            scn.AttachCardsTo(trooper, scn.GetLSCard("blaster"), scn.GetLSCard("blasterTwo"));
            if (backpack)
                scn.AttachCardsTo(trooper, scn.GetLSCard("backpack"));
            scn.EnsureLSForcePile(6);
            scn.LSStartBattleAndSkipToWeaponsSegment(site);
            scn.PrepareLSDestiny(1);
            scn.LSUseCardAction(scn.GetLSCard("blaster"));
            scn.LSChooseCard(scn.GetDSCard("vader"));
            scn.PassAllResponses();
            scn.DSPass();
            assertTrue(scn.AwaitingLSWeaponsSegmentActions());
            assertEquals(backpack, scn.LSCardActionAvailable(scn.GetLSCard("blasterTwo")));
        }
    }
}
