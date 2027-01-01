package com.gempukku.swccgo.cards.set2210.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Batch R8-P: the card-listversion 2210_1103 of 1210_103 keeps the behaviour the current card had before the Master List text (2013) became current; these are the former Card_1210_103_VersionsTests tests run on 2210_1103. */
public class Card_2210_1103_Tests {
    private VirtualTableScenario scenario(String leia, boolean opposingLeader) {
        return new VirtualTableScenario(new HashMap<>() {{
            put("leia", leia); put("dodonna", "1_10");
        }}, new HashMap<>() {{ put("vader", "1_168"); if (opposingLeader) put("motti", "1_164"); }}, 60, 60,
                StartingSetup.LSStartingLocation("1_136"), StartingSetup.DSStartingLocation("12_176"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    private VirtualTableScenario battle(String leia, boolean opposingLeader) {
        var scn = scenario(leia, opposingLeader); scn.StartGame();
        var site = scn.GetLSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetLSCard("leia"), scn.GetLSCard("dodonna"), scn.GetDSCard("vader"));
        if (opposingLeader) scn.MoveCardsToLocation(site, scn.GetDSCard("motti"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.PassAllResponses();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        return scn;
    }

    @Test
    public void CurrentLeiaMayCancelOpponentsLeaderPresent() {
        var scn = battle("2210_1103", true);
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("leia"), "Cancel a leader's game text"));
    }

    @Test
    public void CurrentLeiaMayNotTargetOwnLeader() {
        var scn = battle("2210_1103", false);
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("leia"), "Cancel a leader's game text"));
    }

    @Test
    public void OriginalLeiaMayCancelAnyLeaderWithHer() {
        var scn = battle("2210_103", false);
        assertTrue(scn.LSCardActionAvailable(scn.GetLSCard("leia"), "Cancel a leader's game text"));
    }

    private VirtualTableScenario GetSenateScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("leia", "2210_1103");
                    put("lightSenate", "12_75");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("darkSenate", "12_167");
                    put("motti", "1_164");
                    put("vader", "1_168");
                    put("dsTrooper", "1_194");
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
    public void LeiaStatsIconsAndKeywordsAreCorrect() {
        var scn = GetSenateScenario();
        var card = scn.GetLSCard("leia").getBlueprint();

        assertEquals("Leia", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(4, card.getAbility(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.FEMALE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.WARRIOR);
            add(Icon.PREMIUM);
            add(Icon.LEGACY_BLOCK_1);
        }});
    }

    @Test
    public void LeiaGameTextMayNotBeCanceledAnywhere() {
        var scn = GetSenateScenario();
        var leia = scn.GetLSCard("leia");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), leia);
        assertTrue(scn.game().getModifiersQuerying().isProhibitedFromHavingGameTextCanceled(scn.gameState(), leia));
    }

    @Test
    public void LeiaAtOpponentsGalacticSenateMayLoseOneForceToPlaceHerselfAndACharacterPresentOutOfPlay() {
        var scn = GetSenateScenario();
        var leia = scn.GetLSCard("leia");
        var vader = scn.GetDSCard("vader");
        var senate = scn.GetDSCard("darkSenate");

        scn.StartGame();
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(senate, leia, vader);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("dsTrooper"));
        scn.SkipToLSTurn(Phase.CONTROL);
        int lost = scn.GetLSLostPileCount();

        assertTrue(scn.LSCardActionAvailable(leia, "and other character out of play"));
        scn.LSUseCardAction(leia, "and other character out of play");
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSCard("dsTrooper")));
        scn.LSChooseCard(vader);
        scn.PassAllResponses();
        scn.LSPayRemainingForceLossFromReserveDeck();
        scn.PassAllResponses();
        scn.LSChooseCard(leia);
        scn.PassAllResponses();

        assertEquals(Zone.OUT_OF_PLAY, leia.getZone());
        assertEquals(Zone.OUT_OF_PLAY, vader.getZone());
        assertEquals(lost + 1, scn.GetLSLostPileCount());
    }

    @Test
    public void LeiaMayNotPlaceCharactersOutOfPlayAtYourOwnGalacticSenate() {
        var scn = GetSenateScenario();
        var leia = scn.GetLSCard("leia");
        var senate = scn.GetLSCard("lightSenate");

        scn.StartGame();
        scn.MoveLocationToTable(senate);
        scn.MoveCardsToLocation(senate, leia, scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.CONTROL);

        assertFalse(scn.LSCardActionAvailable(leia));
    }

    @Test
    public void LeiaMayCancelGameTextOfALeaderOnlyOncePerBattle() {
        var scn = GetSenateScenario();
        var leia = scn.GetLSCard("leia");
        var motti = scn.GetDSCard("motti");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, leia, motti, scn.GetDSCard("vader"));
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.LSUseCardAction(leia, "Cancel a leader's game text");
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetDSCard("vader")));
        scn.LSChooseCard(motti);
        scn.PassAllResponses();
        assertTrue(motti.isGameTextCanceled());

        scn.DSPass();
        assertTrue(scn.AwaitingLSWeaponsSegmentActions());
        assertFalse(scn.LSCardActionAvailable(leia));
    }

}
