package com.gempukku.swccgo.cards.set217.light;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.cards.textstates.ModernTextStateSupport.*;
import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

/** Older Players Committee text of 217_29 against the current card. */
public class Card_217_029_TextStates_Tests {
    @Test
    public void BeWithMePrintedTextStateInfoAndStats() {
        var scn = unstarted(cards("card", "217_29o"), cards());
        var card = scn.GetLSCard("card").getBlueprint();
        assertTextState(card, "217_29", "Printed", LocalDate.of(2021, 12, 21),
                "Deploy on an Ahch-To location. Opponent generates no Force here. A Thousand Generations Live In You Now: Rey is power and forfeit +1 for each Jedi out of play. Bring Back The Balance, Rey, As I Did: While [Set 14] Rey in battle, your battle destiny draws and Rey's weapon destiny draws are +1. Feel The Force Flowing Through You: [Set 14] Rey and characters with her may not add battle destiny draws. Rey, The Force Will Be With You, Always: [Set 14] Rey ignores your [Episode VII] objective deployment restrictions.");
        assertEquals(0, card.getDestiny(), 0.01);
        scn.BlueprintIconCheck(card, List.of(Icon.EPIC_EVENT, Icon.EPISODE_VII, Icon.VIRTUAL_SET_17));
    }

    private static VirtualTableScenario game(String id, StartingSetup light) {
        var scn = table(cards("event", id, "temple", "211_46", "rey", "204_9", "setRey", "214_22", "obiwan", "1_21", "yoda", "13_48", "finn", "204_6", "luke", "1_19"),
                cards("trooper", "1_194"), light, StartingSetup.DefaultDSGroundLocation);
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("temple"));
        if (id.equals("217_29o")) scn.AttachCardsTo(scn.GetLSCard("temple"), scn.GetLSCard("event"));
        else scn.MoveCardsToSideOfTable(scn.GetLSCard("event"));
        return scn;
    }

    @Test
    public void BeWithMePrintedDeploysOnAnAhchToLocationWhereOpponentGeneratesNoForce() {
        var scn = started(cards("event", "217_29o", "temple", "211_46"), cards());
        var temple = scn.GetLSCard("temple");
        scn.MoveCardsToHand(scn.GetLSCard("event"));
        stepTo(scn, LS, Phase.DEPLOY);
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("event")));
        scn.MoveLocationToTable(temple);
        stepTo(scn, DS, Phase.CONTROL);
        stepTo(scn, LS, Phase.DEPLOY);
        // The Dark Side starting site is a battleground, so its own text does not stop Force generation here
        float before = scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), temple, DS);
        scn.LSPlayCard(scn.GetLSCard("event"));
        if (mayChoose(scn, LS, temple))
            scn.LSChooseCard(temple);
        settle(scn);
        assertTrue(scn.IsAttachedTo(temple, scn.GetLSCard("event")));
        assertEquals(1, before, 0.01);
        assertEquals(0, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), temple, DS), 0.01);
    }

    @Test
    public void BeWithMePrintedCountsOnlyJediOutOfPlay() {
        for (String id : new String[]{"217_29o", "217_29"}) {
            var scn = game(id, StartingSetup.DefaultLSGroundLocation);
            var rey = scn.GetLSCard("rey");
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), rey, scn.GetLSCard("obiwan"));
            scn.MoveOutOfPlay(scn.GetLSCard("yoda"));
            int bonus = id.equals("217_29o") ? 1 : 2;
            assertEquals(4 + bonus, scn.GetPower(rey));
            assertEquals(7 + bonus, scn.GetForfeit(rey));
        }
    }

    private static boolean addsToDestinies(String id, String rey) {
        var scn = game(id, StartingSetup.DefaultLSGroundLocation);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard(rey), scn.GetLSCard("luke"), scn.GetDSCard("trooper"));
        battle(scn, LS, scn.GetDSStartingLocation());
        for (int i = 0; i < 40 && !scn.LSDecisionAvailable("battle destiny?"); i++)
            step(scn);
        scn.PrepareLSDestiny(3);
        for (int i = 0; i < 40 && !battleDecided(scn); i++)
            step(scn);
        return scn.gameState().getLastMessages().stream().anyMatch(x -> x.contains(" as a 4 for battle destiny"));
    }

    @Test
    public void BeWithMePrintedAddsToBattleDestinyOnlyForSetFourteenRey() {
        assertTrue(addsToDestinies("217_29o", "setRey"));
        assertFalse(addsToDestinies("217_29o", "rey"));
        assertTrue(addsToDestinies("217_29", "rey"));
    }

    private static final StartingSetup OLD_ALLIES = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return cards("allies", "204_32", "jakku", "204_26", "niima", "204_27", "falcon", "206_8");
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
            for (int i = 0; i < 20 && scn.LSAnyDecisionsAvailable() && !scn.LSGetDecision().getText().contains("Activate"); i++)
                step(scn);
        }
    };

    @Test
    public void BeWithMePrintedLetsSetFourteenReyIgnoreYourEpisodeVIIObjective() {
        // Old Allies: you may not deploy Jedi for remainder of game
        for (String id : new String[]{"217_29o", "217_29"}) {
            var scn = game(id, OLD_ALLIES);
            scn.MoveCardsToHand(scn.GetLSCard("setRey"), scn.GetLSCard("obiwan"));
            ready(scn, LS, 10, Phase.DEPLOY);
            assertEquals(id.equals("217_29o"), scn.LSDeployAvailable(scn.GetLSCard("setRey")));
            assertFalse(scn.LSDeployAvailable(scn.GetLSCard("obiwan")));
        }
    }
}
