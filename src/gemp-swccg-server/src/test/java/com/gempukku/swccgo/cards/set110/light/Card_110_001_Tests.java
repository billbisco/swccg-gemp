package com.gempukku.swccgo.cards.set110.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_110_001_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("boushh", "110_1");
                    put("luke", "1_19");
                    put("skate", "1_143");
                    put("dantooine", "1_122");
                    put("mosEisley", "1_133");
                }},
                new HashMap<>() {{
                    put("eisley", "1_295");
                    put("waters", "2_119");
                    put("reserves", "7_242");
                    put("trooper", "1_194");
                    put("city", "7_277");
                }}
        );
    }

    @Test
    public void BoushhStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("boushh").getBlueprint();

        assertEquals("Boushh", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(7, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.PREMIUM);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SPY);
            add(Keyword.FEMALE);
        }});
        assertEquals(4, card.getArmor(), scn.epsilon);
scn.BlueprintPersonaCheck(card, new ArrayList<>() {{
add(Persona.LEIA);
}});
    }

    @Test
    public void BoushhDeploysUndercoverToASiteForTwoLessOnTatooine() {
        var scn = GetScenario();
        var boushh = scn.GetLSCard("boushh");
        var skate = scn.GetLSCard("skate");
        var dantooine = scn.GetLSCard("dantooine");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        //test1: only sites
        //test2: -2 on Tatooine
        //test3: undercover
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, skate);
        scn.MoveCardsToLSHand(boushh);
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(boushh);
        assertTrue(scn.LSHasCardChoicesAvailable(dsSite, lsSite));
        assertFalse(scn.LSHasCardChoiceAvailable(dantooine)); //test1
        assertFalse(scn.LSHasCardChoiceAvailable(skate)); //test1
        scn.LSChooseCard(dsSite);
        scn.PassAllResponses();
        assertAtLocation(dsSite, boushh);
        assertEquals(force - 4, scn.GetLSForcePileCount()); //test2
        assertTrue(boushh.isUndercover()); //test3
    }

    @Test
    public void BoushhDeploysForFullCostElsewhere() {
        var scn = GetScenario();
        var boushh = scn.GetLSCard("boushh");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLSHand(boushh);
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(boushh);
        scn.LSChooseCard(lsSite);
        scn.PassAllResponses();
        assertEquals(force - 6, scn.GetLSForcePileCount());
    }

    @Test
    public void BoushhDeploysForTwoLessOnCoruscant() {
        var scn = GetScenario();
        var boushh = scn.GetLSCard("boushh");
        var city = scn.GetDSCard("city");

        scn.StartGame();
        scn.MoveLocationToTable(city);
        scn.MoveCardsToLSHand(boushh);
        scn.LSActivateForceCheat(6);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(boushh);
        scn.LSChooseCard(city);
        scn.PassAllResponses();
        assertEquals(force - 4, scn.GetLSForcePileCount());
    }

    @Test
    public void BoushhDoesNotProtectForceDrainAtYourOwnSite() {
        var scn = GetScenario();
        var boushh = scn.GetLSCard("boushh");
        var luke = scn.GetLSCard("luke");
        var mosEisley = scn.GetLSCard("mosEisley");
        var reserves = scn.GetDSCard("reserves");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(mosEisley);
        scn.MoveCardsToDSSideOfTable(reserves);
        scn.MoveCardsToDSHand(trooper);
        scn.MoveCardsToLocation(dsSite, boushh);
        scn.MakeCardGoUndercover(boushh);
        scn.MoveCardsToLocation(mosEisley, luke);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(mosEisley);
        assertTrue(scn.DSCardActionAvailable(reserves));
    }

    @Test
    public void BoushhKeepsOpponentFromModifyingForceDrainAtRelatedSite() {
        var scn = GetScenario();
        var boushh = scn.GetLSCard("boushh");
        var luke = scn.GetLSCard("luke");
        var eisley = scn.GetDSCard("eisley");
        var waters = scn.GetDSCard("waters");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        //test1: Dark Waters subtracts 1 without her
        //test2: not while she is undercover at opponent's related site
        scn.MoveLocationToTable(eisley);
        scn.MoveCardsToLocation(eisley, luke);
        scn.AttachCardsTo(eisley, waters);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertEquals(2 - 1, scn.game().getModifiersQuerying().getForceDrainAmount(scn.gameState(), eisley, scn.LS), scn.epsilon); //test1
        scn.MoveCardsToLocation(dsSite, boushh);
        scn.MakeCardGoUndercover(boushh);
        scn.LSForceDrainAt(eisley);
        scn.PassForceDrainStartResponses();
        assertEquals(2, scn.GetForceDrainTotal()); //test2
    }

    @Test
    public void BoushhKeepsOpponentFromCancelingForceDrainAtRelatedSite() {
        var scn = GetScenario();
        var boushh = scn.GetLSCard("boushh");
        var luke = scn.GetLSCard("luke");
        var eisley = scn.GetDSCard("eisley");
        var reserves = scn.GetDSCard("reserves");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(eisley);
        scn.MoveCardsToLocation(eisley, luke);
        scn.MoveCardsToDSSideOfTable(reserves);
        scn.MoveCardsToDSHand(trooper);
        scn.MoveCardsToLocation(dsSite, boushh);
        scn.MakeCardGoUndercover(boushh);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(eisley);
        assertFalse(scn.DSCardActionAvailable(reserves));
        scn.PassForceDrainStartResponses();
        assertEquals(2, scn.GetForceDrainTotal());
    }

    @Test
    public void BoushhDoesNotProtectForceDrainsWhenNotUndercover() {
        var scn = GetScenario();
        var boushh = scn.GetLSCard("boushh");
        var luke = scn.GetLSCard("luke");
        var eisley = scn.GetDSCard("eisley");
        var reserves = scn.GetDSCard("reserves");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(eisley);
        scn.MoveCardsToLocation(eisley, luke);
        scn.MoveCardsToDSSideOfTable(reserves);
        scn.MoveCardsToDSHand(trooper);
        scn.MoveCardsToLocation(dsSite, boushh);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(eisley);
        assertTrue(scn.DSCardActionAvailable(reserves));
    }

    @Test
    public void BoushhIsImmuneToAttritionLessThanThree() {
        var scn = GetScenario();
        var boushh = scn.GetLSCard("boushh");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, boushh);
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), boushh), scn.epsilon);
    }
}
