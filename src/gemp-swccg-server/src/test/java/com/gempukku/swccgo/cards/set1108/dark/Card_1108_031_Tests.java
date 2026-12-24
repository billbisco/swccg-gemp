package com.gempukku.swccgo.cards.set1108.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.LocationPlacementDirection;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.layout.LocationPlacement;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1108_031_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("lsChamber", "6_81");
                }},
                new HashMap<>() {{
                    put("den", "1108_31");
                    put("jquille", "6_110");
                    put("ephant", "6_101");
                    put("trooper", "1_194");
                    put("order", "1109_33");
                    put("dsChamber", "6_162");
                }},
                10, 10,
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
    public void DenOfThievesStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("den").getBlueprint();
        assertEquals("Den Of Thieves", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.EFFECT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_8, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void DenOfThievesDeploysOnTable() {
        var scn = GetScenario();
        var den = scn.GetDSCard("den");
        scn.StartGame();
        scn.MoveCardsToDSHand(den);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(den));
        scn.DSPlayCard(den);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, den);
    }

    @Test
    public void DenOfThievesKeepsForfeitOfYourAliensOfAbilityLessThanThreeFromBeingReduced() {
        var scn = GetScenario();
        var jquille = scn.GetDSCard("jquille");
        var ephant = scn.GetDSCard("ephant");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), jquille, ephant);
        int before = scn.GetForfeit(jquille);
        int ephantBefore = scn.GetForfeit(ephant);
        // Empire's New Order (V): aliens are forfeit -1
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("order"));
        assertEquals(before - 1, scn.GetForfeit(jquille));
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("den"));
        assertEquals(before, scn.GetForfeit(jquille));
        assertEquals(ephantBefore - 1, scn.GetForfeit(ephant));
    }

    /** Dark Side's total from one battle destiny of 3. */
    private int DestinyTotal(String plotter, boolean plotterHere) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("den"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("ephant"), scn.GetDSCard("trooper"), scn.GetLSCard("luke"));
        scn.MoveCardsToLocation(plotterHere ? site : scn.GetLSStartingLocation(), scn.GetDSCard(plotter));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PrepareDSDestiny(3);
        scn.PrepareLSDestiny(0);
        scn.SkipToEndOfPowerSegment(true);
        return scn.GetDSTotalDestiny();
    }

    @Test
    public void DenOfThievesAddsOneToYourBattleDestinyDrawsWhereYouHaveACharacterPlottingToKillJabba() {
        assertEquals(4, DestinyTotal("jquille", true));
        assertEquals(3, DestinyTotal("jquille", false));
    }

    @Test
    public void DenOfThievesRaisesYourConvertedJabbasPalaceSiteForOneForce() {
        var scn = GetScenario();
        var den = scn.GetDSCard("den");
        var yours = scn.GetDSCard("dsChamber");
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(den);
        scn.MoveLocationToTable(yours);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardActionAvailable(den, "Raise"));
        scn.MoveLocationToTable(scn.GetLSCard("lsChamber"), new LocationPlacement(Title.Tatooine, null, null, yours, LocationPlacementDirection.REPLACE));
        scn.SkipToPhase(Phase.DEPLOY);
        assertInZone(Zone.CONVERTED_LOCATIONS, yours);
        scn.DSUseCardAction(den, "Raise");
        scn.DSChooseCard(scn.GetLSCard("lsChamber"));
        scn.PassAllResponses();
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, yours);
        assertEquals(1, scn.GetDSLostPileCount());
    }
}
