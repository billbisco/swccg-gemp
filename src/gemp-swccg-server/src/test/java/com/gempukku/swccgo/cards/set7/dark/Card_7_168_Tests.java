package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.*;

public class Card_7_168_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("chamber", "6_81");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("boelo", "7_168");
                    put("jabba", "6_109");
                    put("bib", "6_98");
                    put("vader", "1_168");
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
    public void BoeloStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("boelo").getBlueprint();

        assertEquals("Boelo", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.WARRIOR);
            add(Icon.ALIEN);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void BoeloDeploysOnTatooineOrToSameLocationAsJabba() {
        var scn = GetScenario();
        var boelo = scn.GetDSCard("boelo");
        //test1: Tatooine only without Jabba there
        //test2: to Cloud City with Jabba there
        scn.StartGame();
        scn.MoveCardsToDSHand(boelo);
        scn.EnsureDSForcePile(4);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(boelo);
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSStartingLocation())); //test1
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSStartingLocation()));
        var other = GetScenario();
        other.StartGame();
        other.MoveCardsToLocation(other.GetLSStartingLocation(), other.GetDSCard("jabba"));
        other.MoveCardsToDSHand(other.GetDSCard("boelo"));
        other.EnsureDSForcePile(4);
        other.SkipToPhase(Phase.DEPLOY);
        other.DSDeployCard(other.GetDSCard("boelo"));
        assertTrue(other.DSHasCardChoiceAvailable(other.GetLSStartingLocation())); //test2
    }

    /** Light Side draws battle destiny against Boelo and the other character. May he cancel it? */
    private boolean MayCancel(VirtualTableScenario scn, PhysicalCardImpl site, String companion) {
        var luke = scn.GetLSCard("luke");
        var chamber = scn.GetLSCard("chamber");
        var trooper = scn.GetLSCard("trooper");
        var boelo = scn.GetDSCard("boelo");
        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(site, luke, trooper, boelo, scn.GetDSCard(companion));
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(3);
        scn.SkipToPowerSegment();
        scn.PassAllResponsesUntil("battle destiny?");
        scn.LSChooseYes();
        return Offered(scn, VirtualTableScenario.DS, boelo);
    }

    @Test
    public void BoeloMayCancelOneOpponentsBattleDestinyWhenInBattleWithYourAlienLeader() {
        var scn = GetScenario();
        var boelo = scn.GetDSCard("boelo");
        //test1: canceled
        assertTrue(MayCancel(scn, scn.GetDSStartingLocation(), "bib"));
        scn.DSUseCardAction(boelo, "Cancel opponent's battle destiny");
        scn.PassAllResponsesUntil("battle destiny?");
        assertEquals(0, scn.GetLSTotalDestiny()); //test1
    }

    @Test
    public void BoeloMayCancelOneOpponentsBattleDestinyAtAudienceChamber() {
        var scn = GetScenario();
        assertTrue(MayCancel(scn, scn.GetLSCard("chamber"), "vader"));
    }

    @Test
    public void BoeloCannotCancelBattleDestinyElsewhereWithoutAlienLeader() {
        var scn = GetScenario();
        assertFalse(MayCancel(scn, scn.GetDSStartingLocation(), "vader"));
    }

    /** Passes responses until the player is offered an action of the card; false if that never happens. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 60 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); ++i) {
            if (player.equals(scn.GetDecidingPlayer()) && scn.ActionAvailable(player, card, ""))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }
}
