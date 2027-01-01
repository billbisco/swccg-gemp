package com.gempukku.swccgo.cards.set5.light;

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

public class Card_5_090_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("pistol", "5_90");
                    put("luke", "1_19");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("vader", "9_113");
                    put("bike", "8_169");
                }},
                20,
                20,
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
    public void LukesBlasterPistolStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("pistol").getBlueprint();

        assertEquals("Luke's Blaster Pistol", card.getTitle());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(CardSubtype.CHARACTER, card.getCardSubtype());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.WEAPON);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.WEAPON);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.BLASTER);
        }});
    }

    @Test
    public void LukesBlasterPistolDeploysOnLukeForOneForce() {
        var scn = GetScenario();
        var pistol = scn.GetLSCard("pistol");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, luke, vader);
        scn.MoveCardsToLSHand(pistol);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(pistol);
        assertFalse(scn.LSHasCardChoiceAvailable(vader));
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertEquals(luke, pistol.getAttachedTo());
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }

    @Test
    public void LukesBlasterPistolDeploysOnYourOtherWarriorForThreeForce() {
        var scn = GetScenario();
        var pistol = scn.GetLSCard("pistol");
        var han = scn.GetLSCard("han");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, han);
        scn.MoveCardsToLSHand(pistol);
        scn.SkipToLSTurn(Phase.DEPLOY);
        int force = scn.GetLSForcePileCount();
        scn.LSDeployCard(pistol);
        scn.LSChooseCard(han);
        scn.PassAllResponses();
        assertEquals(han, pistol.getAttachedTo());
        assertEquals(force - 3, scn.GetLSForcePileCount());
    }

    @Test
    public void LukesBlasterPistolFiredByLukeRemovesImmunityToAttritionEvenIfItMisses() {
        var scn = GetScenario();
        var pistol = scn.GetLSCard("pistol");
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        //test1: 5 + 1 is not more than 6; test2: until the end of the turn
        scn.MoveCardsToLocation(lsSite, luke, vader);
        scn.AttachCardsTo(luke, pistol);
        scn.LSStartBattleAndSkipToWeaponsSegment(lsSite);
        int force = scn.GetLSForcePileCount();
        assertEquals(6, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), vader), scn.epsilon);
        scn.PrepareLSDestiny(5);
        scn.LSUseCardAction(pistol, "Fire");
        scn.LSChooseCard(vader);
        scn.PassAllResponses();
        assertFalse(vader.isHit()); //test1
        assertEquals(0, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), vader), scn.epsilon); //test2
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }

    @Test
    public void LukesBlasterPistolFiredByAnotherWarriorLeavesImmunityAndHitsWithPlusOne() {
        var scn = GetScenario();
        var pistol = scn.GetLSCard("pistol");
        var han = scn.GetLSCard("han");
        var vader = scn.GetDSCard("vader");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, han, vader);
        scn.AttachCardsTo(han, pistol);
        scn.LSStartBattleAndSkipToWeaponsSegment(lsSite);
        scn.PrepareLSDestiny(6);
        scn.LSUseCardAction(pistol, "Fire");
        scn.LSChooseCard(vader);
        scn.PassAllResponses();
        assertTrue(vader.isHit());
        assertEquals(6, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), vader), scn.epsilon);
    }

    @Test
    public void LukesBlasterPistolDoesNotAddOneAgainstVehicle() {
        var scn = GetScenario();
        var pistol = scn.GetLSCard("pistol");
        var han = scn.GetLSCard("han");
        var vader = scn.GetDSCard("vader");
        var bike = scn.GetDSCard("bike");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        //test1: the Speeder Bike has maneuver 4
        scn.MoveCardsToLocation(lsSite, han, bike, vader);
        scn.AttachCardsTo(han, pistol);
        scn.LSStartBattleAndSkipToWeaponsSegment(lsSite);
        int defense = scn.GetDefense(bike);
        scn.PrepareLSDestiny(defense);
        scn.LSUseCardAction(pistol, "Fire");
        scn.LSChooseCard(bike);
        scn.PassAllResponses();
        assertFalse(bike.isHit()); //test1
    }
}
