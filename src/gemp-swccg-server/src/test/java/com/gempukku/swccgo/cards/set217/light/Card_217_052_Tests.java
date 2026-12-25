package com.gempukku.swccgo.cards.set217.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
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

public class Card_217_052_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("thoughts", "217_52");
                    put("quarters", "11_46");
                    put("anakin", "200_2");
                    put("saber", "3_71");
                    put("xwing", "1_146");
                }},
                new HashMap<>() {{
                    put("stormtrooper", "1_194");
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
    public void YourThoughtsDwellOnYourMotherStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("thoughts").getBlueprint();

        assertEquals("Your Thoughts Dwell On Your Mother", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_17, card.getExpansionSet());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_17);
            add(Icon.EFFECT);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
    }

    @Test
    public void YourThoughtsDwellOnYourMotherDeploysOnSlaveQuarters() {
        var scn = GetScenario();
        var thoughts = scn.GetLSCard("thoughts");
        var quarters = scn.GetLSCard("quarters");
        scn.StartGame();
        scn.MoveLocationToTable(quarters);
        scn.MoveCardsToLSHand(thoughts);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(thoughts);
        scn.LSChooseCard(quarters);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(quarters, thoughts));
    }

    @Test
    public void YourThoughtsDwellOnYourMotherDeploysAnakinsLightsaberFromReserveDeckOncePerTurn() {
        var scn = GetScenario();
        var thoughts = scn.GetLSCard("thoughts");
        var quarters = scn.GetLSCard("quarters");
        var anakin = scn.GetLSCard("anakin");
        var saber = scn.GetLSCard("saber");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(quarters);
        scn.AttachCardsTo(quarters, thoughts);
        scn.MoveCardsToLocation(site, anakin);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(saber);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.LSUseCardAction(thoughts, "from Reserve Deck");
        scn.PassAllResponses();
        scn.LSChooseCard(saber);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(anakin, saber));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(thoughts));
    }

    @Test
    public void YourThoughtsDwellOnYourMotherLosesOneForceToDeployAnakinsLightsaberFromLostPile() {
        var scn = GetScenario();
        var thoughts = scn.GetLSCard("thoughts");
        var quarters = scn.GetLSCard("quarters");
        var anakin = scn.GetLSCard("anakin");
        var saber = scn.GetLSCard("saber");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(quarters);
        scn.AttachCardsTo(quarters, thoughts);
        scn.MoveCardsToLocation(site, anakin);
        scn.MoveCardsToTopOfLSLostPile(saber);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSUseCardAction(thoughts, "from Lost Pile");
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.LSChooseCard(saber);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(anakin, saber));
        assertEquals(1, scn.GetLSLostPileCount());
    }
}
