package com.gempukku.swccgo.cards.set1111.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1111_024_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("leia", "1_17");
                    put("han", "1_11");
                }},
                new HashMap<>() {{
                    put("ship", "1111_24");
                    put("vader", "1_168");
                    put("trooper", "1_194");
                    put("rifle", "1_312");
                    put("saber", "1_324");
                    put("boba", "108_5");
                    put("rifle2", "1_312");
                    put("trooper2", "1_194");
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
    public void IWantThatShipStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("ship").getBlueprint();
        assertEquals("I Want That Ship", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_11, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void IWantThatShipDeploysOnYourOccupiedBattleground() {
        var scn = GetScenario();
        var ship = scn.GetDSCard("ship");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.MoveCardsToDSHand(ship);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(ship);
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetLSStartingLocation()));
        scn.DSChooseCard(site);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(site, ship));
    }

    private VirtualTableScenario Battle() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("luke"), scn.GetLSCard("leia"), scn.GetLSCard("han"),
                scn.GetDSCard("vader"), scn.GetDSCard("boba"), scn.GetDSCard("trooper"), scn.GetDSCard("trooper2"));
        scn.AttachCardsTo(site, scn.GetDSCard("ship"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("rifle"));
        scn.AttachCardsTo(scn.GetDSCard("trooper2"), scn.GetDSCard("rifle2"));
        scn.DSActivateForceCheat(6);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        return scn;
    }

    private void Hit(VirtualTableScenario scn, String weapon, String target) {
        scn.PrepareDSDestiny(6);
        scn.PrepareDSDestiny(6);
        scn.DSUseCardAction(scn.GetDSCard(weapon), "Fire");
        scn.DSChooseCard(scn.GetLSCard(target));
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard(target).isHit());
    }

    @Test
    public void IWantThatShipIsCumulativeAndSmallerForLightsaber() {
        var scn = Battle();
        assertEquals(9, scn.GetLSTotalPower());
        Hit(scn, "rifle", "luke");
        assertEquals(5, scn.GetLSTotalPower());
        scn.LSPass();
        Hit(scn, "saber", "leia");
        assertEquals(3, scn.GetLSTotalPower());
    }

    @Test
    public void IWantThatShipIgnoresHitByPermanentWeapon() {
        var scn = Battle();
        Hit(scn, "boba", "luke");
        assertEquals(9, scn.GetLSTotalPower());
    }

    @Test
    public void IWantThatShipCountsTheSameTargetOnlyOnce() {
        var scn = Battle();
        Hit(scn, "rifle", "luke");
        scn.LSPass();
        Hit(scn, "rifle2", "luke");
        assertEquals(5, scn.GetLSTotalPower());
    }
}
