package com.gempukku.swccgo.cards.set105.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_105_006_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("corellian", "2_6");
                    put("rayc", "6_34");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("influence", "105_6");
                    put("jabba", "6_109");
                    put("bossk", "4_92");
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
    public void JabbasInfluenceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("influence").getBlueprint();

        assertEquals("Jabba's Influence", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.FIRST_ANTHOLOGY, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    @Test
    public void JabbasInfluenceDeploysOnlyOnYourGangsterOrBountyHunter() {
        var scn = GetScenario();
        var influence = scn.GetDSCard("influence");
        var jabba = scn.GetDSCard("jabba");
        var bossk = scn.GetDSCard("bossk");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(influence);
        scn.MoveCardsToLocation(dsLocation, jabba, bossk, vader);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(influence);
        assertTrue(scn.DSHasCardChoicesAvailable(jabba, bossk));
        assertFalse(scn.DSHasCardChoiceAvailable(vader));
        scn.DSChooseCard(jabba);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(jabba, influence));
    }

    @Test
    public void JabbasInfluenceTargetsSmugglerOrCharacterWithAbilityOfOnePresent() {
        var scn = GetScenario();
        //test1: a smuggler of any ability, and a character of ability 1
        //test2: nobody else, and nobody at another site
        var corellian = scn.GetLSCard("corellian");
        var rayc = scn.GetLSCard("rayc");
        var luke = scn.GetLSCard("luke");
        var influence = scn.GetDSCard("influence");
        var jabba = scn.GetDSCard("jabba");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        var lsLocation = scn.GetLSStartingLocation();
        scn.AttachCardsTo(jabba, influence);
        scn.MoveCardsToLocation(dsLocation, jabba, rayc, luke, scn.GetLSFiller(1));
        scn.MoveCardsToLocation(lsLocation, corellian);
        scn.EnsureDSForcePile(5);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSUseCardAction(influence);
        assertTrue(scn.DSHasCardChoicesAvailable(rayc, scn.GetLSFiller(1))); //test1
        assertFalse(scn.DSHasCardChoiceAvailable(luke)); //test2
        assertFalse(scn.DSHasCardChoiceAvailable(corellian));
    }

    @Test
    public void JabbasInfluenceOpponentMayUseFiveForceToKeepCharacter() {
        var scn = GetScenario();
        //test1: you use 3 Force
        //test2: opponent uses 5 and the character stays
        //test3: once per control phase, and again next turn
        var rayc = scn.GetLSCard("rayc");
        var influence = scn.GetDSCard("influence");
        var jabba = scn.GetDSCard("jabba");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, jabba, rayc);
        scn.AttachCardsTo(jabba, influence);
        scn.EnsureDSForcePile(8);
        scn.EnsureLSForcePile(8);
        scn.SkipToPhase(Phase.CONTROL);
        int yours = scn.GetDSForcePileCount();
        int opponents = scn.GetLSForcePileCount();
        scn.DSUseCardAction(influence);
        scn.DSChooseCard(rayc);
        scn.PassAllResponses();
        assertEquals(yours - 3, scn.GetDSForcePileCount()); //test1
        scn.LSChoose("Use 5 Force");
        scn.PassAllResponses();
        assertEquals(opponents - 5, scn.GetLSForcePileCount()); //test2
        assertAtLocation(dsLocation, rayc);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(influence)); //test3
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(scn.DSCardActionAvailable(influence));
    }

    @Test
    public void JabbasInfluenceOpponentMayReturnCharacterToHand() {
        var scn = GetScenario();
        var rayc = scn.GetLSCard("rayc");
        var influence = scn.GetDSCard("influence");
        var jabba = scn.GetDSCard("jabba");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, jabba, rayc);
        scn.AttachCardsTo(jabba, influence);
        scn.EnsureDSForcePile(8);
        scn.EnsureLSForcePile(8);
        scn.SkipToPhase(Phase.CONTROL);
        int opponents = scn.GetLSForcePileCount();
        scn.DSUseCardAction(influence);
        scn.DSChooseCard(rayc);
        scn.PassAllResponses();
        scn.LSChoose("Return");
        scn.PassAllResponses();
        assertInHand(rayc);
        assertEquals(opponents, scn.GetLSForcePileCount());
    }

    @Test
    public void JabbasInfluenceReturnsCharacterToHandIfOpponentHasOnlyFourForce() {
        var scn = GetScenario();
        var rayc = scn.GetLSCard("rayc");
        var influence = scn.GetDSCard("influence");
        var jabba = scn.GetDSCard("jabba");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, jabba, rayc);
        scn.AttachCardsTo(jabba, influence);
        scn.EnsureDSForcePile(8);
        scn.EnsureLSForcePile(8);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainLSForcePileTo(4);
        scn.DSUseCardAction(influence);
        scn.DSChooseCard(rayc);
        scn.PassAllResponses();
        assertInHand(rayc);
        assertEquals(4, scn.GetLSForcePileCount());
    }

    @Test
    public void JabbasInfluenceMayNotBeUsedDuringOpponentsControlPhase() {
        var scn = GetScenario();
        var rayc = scn.GetLSCard("rayc");
        var influence = scn.GetDSCard("influence");
        var jabba = scn.GetDSCard("jabba");

        scn.StartGame();
        var dsLocation = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(dsLocation, jabba, rayc);
        scn.AttachCardsTo(jabba, influence);
        scn.EnsureDSForcePile(8);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(influence));
    }
}
