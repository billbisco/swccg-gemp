package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_6_032_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "6_32");
                    put("luke", "1_19");
                    put("rescue", "6_49");
                    put("r2", "2_14");
                }},
                new HashMap<>() {{
                    put("boba", "5_91");
                    put("jabba", "6_109");
                    put("vader", "1_168");
                    put("bossk", "4_92");
                }},
                20,
                15,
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
    public void PrincessLeiaOrganaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("leia").getBlueprint();

        assertEquals("Princess Leia Organa", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.REBEL);
            add(Icon.JABBAS_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.FEMALE);
        }});
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
            add(Persona.LEIA);
        }});
        assertTrue(card.hasImmunityToAttritionAttribute());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
    }

    @Test
    public void PrincessLeiaOrganaDeploysFreeAsEscortedCaptiveOfJabbaOrBountyHunter() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        var boba = scn.GetDSCard("boba");
        var jabba = scn.GetDSCard("jabba");
        var vader = scn.GetDSCard("vader");

        //test1: only Jabba or a bounty hunter may be chosen
        //test2: free, as an escorted captive
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, boba, jabba, vader);
        scn.MoveCardsToLSHand(leia);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.DrainLSForcePileTo(0);
        scn.LSDeployCard(leia);
        assertTrue(scn.LSHasCardChoicesAvailable(boba, jabba)); //test1
        assertFalse(scn.LSHasCardChoiceAvailable(vader));
        scn.LSChooseCard(boba);
        scn.PassAllResponses();

        assertTrue(leia.isCaptive()); //test2
        assertTrue(scn.IsAttachedTo(boba, leia));
    }

    @Test
    public void PrincessLeiaOrganaMayNotDeployWithoutJabbaOrBountyHunter() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        scn.MoveCardsToLSHand(leia);
        scn.SkipToLSTurn(Phase.DEPLOY);

        assertFalse(scn.LSDeployAvailable(leia));
    }

    @Test
    public void PrincessLeiaOrganaYouMayNotInitiateBattleThereOnSameTurn() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        var luke = scn.GetLSCard("luke");
        var boba = scn.GetDSCard("boba");

        //test1: not on the turn she deploys
        //test2: again on your next turn
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, boba, luke);
        scn.MoveCardsToLSHand(leia);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(leia);
        scn.LSChooseCard(boba);
        scn.PassAllResponses();
        scn.SkipToPhase(Phase.BATTLE);
        assertFalse(scn.LSCanInitiateBattle(site)); //test1
        scn.SkipToLSTurn(Phase.BATTLE);
        assertTrue(scn.LSCanInitiateBattle(site)); //test2
    }

    @Test
    public void PrincessLeiaOrganaCaptiveReducesForfeitOfOpponentsUniqueAliensAtSameSite() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        var boba = scn.GetDSCard("boba");
        var jabba = scn.GetDSCard("jabba");
        var vader = scn.GetDSCard("vader");
        var bossk = scn.GetDSCard("bossk");

        //test1: unique alien at same site
        //test2: not an Imperial, nor an alien elsewhere
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, boba, jabba, vader);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), bossk);
        int jabbaForfeit = scn.GetForfeit(jabba);
        int vaderForfeit = scn.GetForfeit(vader);
        int bosskForfeit = scn.GetForfeit(bossk);
        scn.CaptureCardWith(boba, leia);
        assertEquals(jabbaForfeit - 2, scn.GetForfeit(jabba)); //test1
        assertEquals(vaderForfeit, scn.GetForfeit(vader)); //test2
        assertEquals(bosskForfeit, scn.GetForfeit(bossk));
    }

    @Test
    public void PrincessLeiaOrganaRetrievesFiveForceWhenReleased() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        var rescue = scn.GetLSCard("rescue");
        var r2 = scn.GetLSCard("r2");
        var boba = scn.GetDSCard("boba");

        //test1: retrieves 5 Force
        //test2: immune to attrition < 3 once free
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, boba, r2);
        scn.CaptureCardWith(boba, leia);
        scn.AttachCardsTo(r2, rescue);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFillerRange(1, 7));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(rescue);
        scn.LSChooseCard(leia);
        scn.PassAllResponses();
        scn.LSChooseRally();
        scn.PassAllResponses();

        assertEquals(2, scn.GetLSLostPileCount()); //test1
        assertAtLocation(site, leia);
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), leia), scn.epsilon); //test2
    }
}
