package com.gempukku.swccgo.cards.set6.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_6_149_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("alter", "1_71");
                    put("rebel", "1_28");
                }},
                new HashMap<>() {{
                    put("scum", "6_149");
                    put("chamber", "6_162");
                    put("dungeon", "6_164");
                    put("pit", "6_166");
                    put("weequay", "6_131");
                    put("hunter", "1_189");
                    put("trooper", "1_194");
                    put("vader", "1_168");
                    put("infiltrator", "12_182");
                    put("tie", "1_304");
                }},
                10,
                10,
                StartingSetup.LSStartingLocation("6_87"),
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void ScumAndVillainyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("scum").getBlueprint();

        assertEquals("Scum And Villainy", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
    }

    @Test
    public void ScumAndVillainyReducesDeployOfAliensAndStarshipsWhileOnlyAliensProvideAbility() {
        var scn = GetScenario();
        var scum = scn.GetDSCard("scum");
        var chamber = scn.GetDSCard("chamber");
        var weequay = scn.GetDSCard("weequay");
        var hunter = scn.GetDSCard("hunter");
        var trooper = scn.GetDSCard("trooper");
        var tie = scn.GetDSCard("tie");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(dsSite, weequay);
        scn.MoveCardsToDSHand(scum, hunter, trooper, tie);
        assertEquals(4, scn.GetDeployCost(hunter), scn.epsilon);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(scum);
        assertTrue(scn.DSHasCardChoiceAvailable(chamber));
        assertFalse(scn.DSHasCardChoiceAvailable(dsSite));
        scn.DSChooseCard(chamber);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(chamber, scum));
        assertEquals(3, scn.GetDeployCost(hunter), scn.epsilon);
        assertEquals(0, scn.GetDeployCost(tie), scn.epsilon);
        assertEquals(1, scn.GetDeployCost(trooper), scn.epsilon);

        scn.MoveCardsToLocation(dsSite, trooper);
        assertEquals(4, scn.GetDeployCost(hunter), scn.epsilon);
        assertEquals(1, scn.GetDeployCost(tie), scn.epsilon);
    }

    @Test
    public void ScumAndVillainyGivesNothingWhileYouHaveNoAbilityOnTable() {
        var scn = GetScenario();
        var scum = scn.GetDSCard("scum");
        var chamber = scn.GetDSCard("chamber");
        var hunter = scn.GetDSCard("hunter");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.AttachCardsTo(chamber, scum);
        scn.MoveCardsToDSHand(hunter);
        scn.SkipToPhase(Phase.DEPLOY);
        assertEquals(4, scn.GetDeployCost(hunter), scn.epsilon);
    }

    @Test
    public void ScumAndVillainyAllowsNonAlienPilotOfIndependentStarship() {
        var scn = GetScenario();
        var scum = scn.GetDSCard("scum");
        var chamber = scn.GetDSCard("chamber");
        var hunter = scn.GetDSCard("hunter");
        var vader = scn.GetDSCard("vader");
        var infiltrator = scn.GetDSCard("infiltrator");
        var tie = scn.GetDSCard("tie");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.AttachCardsTo(chamber, scum);
        scn.MoveCardsToLocation(lsSite, infiltrator);
        scn.BoardAsPilot(infiltrator, vader);
        scn.MoveCardsToDSHand(hunter);
        assertEquals(3, scn.GetDeployCost(hunter), scn.epsilon);

        scn.MoveCardsToLocation(lsSite, tie);
        assertEquals(4, scn.GetDeployCost(hunter), scn.epsilon);
    }

    @Test
    public void ScumAndVillainyRetrievesTwoForceWhenYouInitiateBattle() {
        var scn = GetScenario();
        var rebel = scn.GetLSCard("rebel");
        var scum = scn.GetDSCard("scum");
        var chamber = scn.GetDSCard("chamber");
        var weequay = scn.GetDSCard("weequay");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.AttachCardsTo(chamber, scum);
        scn.MoveCardsToLocation(dsSite, weequay, rebel);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFillerRange(3).toArray(new PhysicalCardImpl[0]));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(dsSite);
        scn.PassAllResponses();
        assertEquals(1, scn.GetDSLostPileCount());
    }

    @Test
    public void ScumAndVillainyRetrievesNothingWhenOpponentInitiatesBattleOrAnImperialProvidesAbility() {
        var scn = GetScenario();
        var rebel = scn.GetLSCard("rebel");
        var scum = scn.GetDSCard("scum");
        var chamber = scn.GetDSCard("chamber");
        var weequay = scn.GetDSCard("weequay");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.AttachCardsTo(chamber, scum);
        scn.MoveCardsToLocation(dsSite, weequay, rebel);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(dsSite);
        scn.PassAllResponses();
        assertTrue(scn.IsActiveBattle());
        assertEquals(2, scn.GetDSLostPileCount());
    }

    @Test
    public void ScumAndVillainyIsImmuneToAlterWhileYouControlThreeJabbasPalaceSites() {
        var scn = GetScenario();
        var alter = scn.GetLSCard("alter");
        var rebel = scn.GetLSCard("rebel");
        var scum = scn.GetDSCard("scum");
        var chamber = scn.GetDSCard("chamber");
        var dungeon = scn.GetDSCard("dungeon");
        var pit = scn.GetDSCard("pit");
        var weequay = scn.GetDSCard("weequay");
        var hunter = scn.GetDSCard("hunter");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveLocationToTable(dungeon);
        scn.MoveLocationToTable(pit);
        scn.AttachCardsTo(chamber, scum);
        scn.MoveCardsToLocation(chamber, weequay);
        scn.MoveCardsToLocation(dungeon, hunter);
        scn.MoveCardsToLocation(dsSite, rebel);
        scn.MoveCardsToLSHand(alter);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardPlayAvailable(alter));
        scn.MoveCardsToLocation(pit, trooper);
        scn.LSPass();
        scn.DSPass();
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(alter));
    }
}
