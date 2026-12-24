package com.gempukku.swccgo.cards.set1106.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1106_026_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("day", "1106_26");
                    put("boba", "108_5");
                    put("vader", "1_168");
                    put("vaderSaber", "1_324");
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
    public void ADayLongRememberedStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("day").getBlueprint();

        assertEquals("A Day Long Remembered", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.EFFECT);
        }});
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_6, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void ADayLongRememberedDeploysOnTable() {
        var scn = GetScenario();
        var day = scn.GetDSCard("day");

        scn.StartGame();
        scn.MoveCardsToDSHand(day);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertTrue(scn.DSCardPlayAvailable(day));
        scn.DSPlayCard(day);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, day);
    }

    @Test
    public void ADayLongRememberedStopsYourPermanentWeaponsButNotYourLightsaberCard() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("day"));
        scn.MoveCardsToLocation(site, scn.GetDSCard("boba"), scn.GetDSCard("vader"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("vaderSaber"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        assertTrue(scn.DSCardActionAvailable(scn.GetDSCard("vaderSaber"), "Fire"));
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("boba"), "Fire"));
    }
}
