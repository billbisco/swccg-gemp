package com.gempukku.swccgo.cards.set601.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_601_227_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "601_227");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("senate", "12_167");
                    put("commander", "2_91");
                    put("vader", "1_168");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                "anything_goes"
        );
    }

    @Test
    public void LeiaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("leia").getBlueprint();

        assertEquals("Leia", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.LEGACY, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Species.ALDERAANIAN, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.WARRIOR);
            add(Icon.PREMIUM);
            add(Icon.LEGACY_BLOCK_1);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.FEMALE);
        }});
    }

    @Test
    public void LeiaLosesOneForceToPlaceHerselfAndCharacterPresentOutOfPlayAtOpponentsSenate() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        var senate = scn.GetDSCard("senate");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(senate, leia, vader);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(leia, "out of play");
        scn.LSChooseCard(vader);
        scn.PassAllResponses();
        scn.LSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.LSChooseCard(leia);
        scn.PassAllResponses();
        assertInZone(Zone.OUT_OF_PLAY, leia, vader);
        assertEquals(1, scn.GetLSLostPileCount());
    }

    @Test
    public void LeiaMayNotPlaceCharactersOutOfPlayElsewhere() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, leia, vader);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardActionAvailable(leia));
    }

    @Test
    public void LeiaCancelsGameTextOfLeaderOfAbilityLessThanFiveDuringBattle() {
        var scn = GetScenario();
        var leia = scn.GetLSCard("leia");
        var commander = scn.GetDSCard("commander");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, leia, commander, vader);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.LSUseCardAction(leia, "Cancel a leader's game text");
        assertTrue(scn.LSHasCardChoiceNotAvailable(vader));
        scn.LSChooseCard(commander);
        scn.PassAllResponses();
        assertTrue(commander.isGameTextCanceled());
    }
}
