package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_12_153_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("quigon", "11_10");
                    put("luke", "9_24");
                    put("padawan", "11_6");
                }},
                new HashMap<>() {{
                    put("strikes", "12_153");
                    put("maul", "11_54");
                    put("vader", "1_168");
                    put("saber", "11_99");
                    put("rifle", "1_312");
                    put("saber2", "1_324");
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
    public void MaulStrikesStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("strikes").getBlueprint();

        assertEquals("Maul Strikes", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private static final String ADD_ONE = "Add one battle destiny";
    private static final String ADD_TWO = "Add two battle destiny";
    private static final String TAKE = "Take lightsaber";
    private static final String DUEL = "Initiate duel";

    private VirtualTableScenario battleBetween(String darkCharacter, String... lightCharacters) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(scn.GetDSCard("strikes"));
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard(darkCharacter));
        for (var character : lightCharacters) {
            scn.MoveCardsToLocation(site, scn.GetLSCard(character));
        }
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassBattleStartResponses();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        return scn;
    }

    @Test
    public void MaulStrikesAddsOneBattleDestinyWithMaulInBattleWithJedi() {
        var scn = battleBetween("maul", "luke");
        int destinies = scn.GetDSBattleDestinyCount();
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("strikes"), ADD_TWO));
        scn.DSPlayCardAndPassResponses(scn.GetDSCard("strikes"), ADD_ONE);
        assertEquals(destinies + 1, scn.GetDSBattleDestinyCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetDSCard("strikes"));
    }

    @Test
    public void MaulStrikesAddsTwoBattleDestiniesIfJediIsQuiGon() {
        var scn = battleBetween("maul", "quigon");
        int destinies = scn.GetDSBattleDestinyCount();
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("strikes"), ADD_ONE));
        scn.DSPlayCardAndPassResponses(scn.GetDSCard("strikes"), ADD_TWO);
        assertEquals(destinies + 2, scn.GetDSBattleDestinyCount());
    }

    @Test
    public void MaulStrikesAddsNoBattleDestinyWithoutMaulOrWithoutJedi() {
        var withoutMaul = battleBetween("vader", "luke");
        assertFalse(withoutMaul.DSCardPlayAvailable(withoutMaul.GetDSCard("strikes"), "battle destiny"));
        var withoutJedi = battleBetween("maul", "padawan");
        assertFalse(withoutJedi.DSCardPlayAvailable(withoutJedi.GetDSCard("strikes"), "battle destiny"));
    }

    @Test
    public void MaulStrikesUsesOneForceToTakeAnyLightsaberIntoHandFromReserveDeck() {
        var scn = GetScenario();
        var strikes = scn.GetDSCard("strikes");
        scn.MoveCardsToDSHand(strikes);
        scn.StartGame();
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(strikes, TAKE);
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount());
        scn.ChooseCardBPFromSelection(scn.DS, scn.GetDSCard("saber2"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("saber2"));
        assertEquals(force - 1, scn.GetDSForcePileCount());
        assertInZone(Zone.TOP_OF_LOST_PILE, strikes);
    }

    @Test
    public void MaulStrikesMayNotTakeLightsaberWithoutForce() {
        var scn = GetScenario();
        scn.MoveCardsToDSHand(scn.GetDSCard("strikes"));
        scn.StartGame();
        scn.SkipToPhase(Phase.CONTROL);
        scn.DrainDSForcePileTo(0);
        scn.PassControlActions();
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("strikes"), TAKE));
    }

    private VirtualTableScenario duel(int dark1, int dark2, int light1, int light2) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToDSHand(scn.GetDSCard("strikes"));
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("maul"), scn.GetLSCard("luke"), scn.GetLSCard("padawan"));
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayCard(scn.GetDSCard("strikes"), DUEL);
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetLSCard("padawan")));
        scn.PrepareDSDestiny(dark1);
        scn.PrepareDSDestiny(dark2);
        scn.PrepareLSDestiny(light1);
        scn.PrepareLSDestiny(light2);
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        for (int i = 0; i < 4; i++) {
            scn.PassAllResponses();
        }
        return scn;
    }

    @Test
    public void MaulStrikesDuelLoserWithLowestTotalIsLost() {
        //ability is not added
        var lukeLoses = duel(3, 4, 1, 5);
        assertInZone(Zone.TOP_OF_LOST_PILE, lukeLoses.GetLSCard("luke"));
        assertAtLocation(lukeLoses.GetDSStartingLocation(), lukeLoses.GetDSCard("maul"));

        var maulLoses = duel(1, 5, 3, 4);
        assertInZone(Zone.TOP_OF_LOST_PILE, maulLoses.GetDSCard("maul"));
        assertAtLocation(maulLoses.GetDSStartingLocation(), maulLoses.GetLSCard("luke"));
    }

    @Test
    public void MaulStrikesDuelTieMakesNobodyLost() {
        var tie = duel(3, 4, 2, 5);
        assertAtLocation(tie.GetDSStartingLocation(), tie.GetLSCard("luke"), tie.GetDSCard("maul"));
    }

    @Test
    public void MaulStrikesMayNotDuelJediAtAnotherSite() {
        var scn = GetScenario();
        scn.MoveCardsToDSHand(scn.GetDSCard("strikes"));
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("maul"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("strikes"), DUEL));
    }
}
