package com.gempukku.swccgo.cards.set1112.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1112_017_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("orri", "1112_17");
                    put("rifle", "1_153");
                    put("rifle2", "1109_1");
                    put("planning", "15_91");
                    put("sense", "1_109");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("blaster", "1_317");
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
    public void StatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("orri").getBlueprint();
        assertEquals("Orrimaarko", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(5, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
            add(Keyword.LEADER);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.WARRIOR);
            add(Icon.ENDOR);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_12, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private VirtualTableScenario Searching() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("orri"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("sense"), scn.GetLSCard("luke"), scn.GetLSCard("rifle"), scn.GetLSCard("rifle2"), scn.GetLSCard("planning"));
        scn.LSUseCardAction(scn.GetLSCard("orri"), "Take rifle and/or Interrupt");
        scn.PassAllResponses();
        return scn;
    }

    @Test
    public void OrrimaarkoTakesRifleAndInterruptWithScoutOncePerGame() {
        var scn = Searching();
        assertEquals(3, scn.LSGetSelectableCount());
        scn.LSChooseCards(scn.GetLSCard("rifle"), scn.GetLSCard("planning"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("rifle"), scn.GetLSCard("planning"));
        scn.SkipToDSTurn();
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("orri")));
    }

    @Test
    public void OrrimaarkoMayTakeOnlyTheRifle() {
        var scn = Searching();
        scn.LSChooseCards(scn.GetLSCard("rifle"));
        System.out.println("DBGo "+String.join(",", scn.LSGetADParam("cardId"))+"|"+String.join(",", scn.LSGetADParam("blueprintId"))+"|"+scn.LSGetChoiceMin()+scn.LSGetChoiceMax());
        scn.LSDecided("");
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("rifle"));
        assertInZone(Zone.RESERVE_DECK, scn.GetLSCard("planning"), scn.GetLSCard("rifle2"));
    }

    private void FireAtOrrimaarko(boolean exterior, boolean alone, boolean hit) {
        var scn = GetScenario();
        scn.StartGame();
        var site = exterior ? scn.GetDSStartingLocation() : scn.GetLSStartingLocation();
        var orri = scn.GetLSCard("orri");
        scn.MoveCardsToLocation(site, orri, scn.GetDSCard("trooper"));
        if (!alone)
            scn.MoveCardsToLocation(site, scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("blaster"));
        scn.DSActivateForceCheat(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareDSDestiny(5);
        scn.DSUseCardAction(scn.GetDSCard("blaster"), "Fire");
        scn.DSChooseCard(orri);
        scn.PassAllResponses();
        assertEquals(hit, orri.isHit());
    }

    @Test
    public void OrrimaarkoAloneAtExteriorSiteMakesOpponentsWeaponDestinyMinusTwo() {
        FireAtOrrimaarko(true, true, false);
    }

    @Test
    public void OrrimaarkoDoesNotReduceWeaponDestinyAtInteriorSite() {
        FireAtOrrimaarko(false, true, true);
    }

    @Test
    public void OrrimaarkoDoesNotReduceWeaponDestinyWhenNotAlone() {
        FireAtOrrimaarko(true, false, true);
    }

    @Test
    public void OrrimaarkoIsImmuneToAttritionLessThanFour() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("orri"));
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("orri")), scn.epsilon);
    }
}
