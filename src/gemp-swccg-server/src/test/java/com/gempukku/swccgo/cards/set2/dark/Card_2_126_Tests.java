package com.gempukku.swccgo.cards.set2.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_2_126_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("binoculars", "1_35");
                    put("kabe", "1_14");
                    put("alter", "1_71");
                    put("pistol", "1_152");
                }},
                new HashMap<>() {{
                    put("corey", "2_126");
                    put("trooper", "1_194");
                    put("fourLom", "4_91");
                    put("blaster", "1_317");
                }},
                10,
                10,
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
    public void SwillaCoreyStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("corey").getBlueprint();

        assertEquals("Swilla Corey", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.A_NEW_HOPE);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    @Test
    public void SwillaCoreyGivesYourNonThiefThiefSkillAndStealsDeviceIfDestinyIsLower() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var binoculars = scn.GetLSCard("binoculars");
        var pistol = scn.GetLSCard("pistol");
        var corey = scn.GetDSCard("corey");
        var trooper = scn.GetDSCard("trooper");
        var fourLom = scn.GetDSCard("fourLom");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, trooper, fourLom, luke);
        scn.AttachCardsTo(luke, binoculars, pistol);
        scn.MoveCardsToDSHand(corey);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(corey);
        assertTrue(scn.DSHasCardChoicesNotAvailable(fourLom, luke));
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(trooper, corey));
        assertTrue(scn.HasKeyword(trooper, Keyword.THIEF));

        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.PrepareDSDestiny(2);
        scn.DSUseCardAction(corey);
        assertTrue(scn.DSHasCardChoiceNotAvailable(pistol));
        scn.DSChooseCard(binoculars);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(trooper, binoculars));
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(corey));
    }

    @Test
    public void SwillaCoreyDoesNotStealDeviceIfDestinyIsEqual() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var binoculars = scn.GetLSCard("binoculars");
        var corey = scn.GetDSCard("corey");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, trooper, luke);
        scn.AttachCardsTo(luke, binoculars);
        scn.MoveCardsToDSHand(corey);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCardAndPassResponses(corey, trooper);
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.PrepareDSDestiny(3);
        scn.DSUseCardAction(corey);
        scn.DSChooseCard(binoculars);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(luke, binoculars));
    }

    @Test
    public void SwillaCoreyDeployedOnWeaponPreventsTheft() {
        var scn = GetScenario();
        var kabe = scn.GetLSCard("kabe");
        var corey = scn.GetDSCard("corey");
        var trooper = scn.GetDSCard("trooper");
        var blaster = scn.GetDSCard("blaster");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, trooper, kabe);
        scn.AttachCardsTo(trooper, blaster);
        scn.MoveCardsToDSHand(corey);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(corey, "weapon");
        scn.DSChooseCard(blaster);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(blaster, corey));
        assertFalse(scn.HasKeyword(trooper, Keyword.THIEF));
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardActionAvailable(kabe));
        scn.MoveCardsToTopOfOwnLostPile(corey);
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.LSCardActionAvailable(kabe));
    }

    @Test
    public void SwillaCoreyIsImmuneToAlter() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var alter = scn.GetLSCard("alter");
        var corey = scn.GetDSCard("corey");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, trooper, luke);
        scn.MoveCardsToDSHand(corey);
        scn.MoveCardsToLSHand(alter);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCardAndPassResponses(corey, trooper);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertTrue(scn.AwaitingLSControlPhaseActions());
        assertFalse(scn.LSCardPlayAvailable(alter));
    }
}
