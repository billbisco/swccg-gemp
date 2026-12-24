package com.gempukku.swccgo.cards.set205.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;

import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_205_013_Tests {
    /** An Objective outside the deck, so that the game does not start with it. */
    private static final StartingSetup OBJECTIVE_OUTSIDE_DECK = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() {
            return new HashMap<>() {{
                put("objective", "10_29"); // Agents Of Black Sun
            }};
        }

        @Override
        public void Setup(VirtualTableScenario scn) {
        }
    };

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("solo", "15_14"); // Solo
                    put("chewie", "15_3"); // Chewbacca
                }},
                new HashMap<>() {{
                    put("hondo", "205_13"); // Hondo Ohnaka
                    put("guard", "6_131"); // Weequay Hunter
                    put("hunter", "6_132"); // Weequay Marksman
                    put("chamber", "6_162"); // Jabba's Palace: Audience Chamber
                    put("fett", "15_157"); // Boba Fett
                    put("aurra", "11_51"); // Aurra Sing
                    put("slave", "5_177"); // Slave I
                    put("crumb", "226_11"); // Salacious Crumb, a Kowakian
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, OBJECTIVE_OUTSIDE_DECK,
                VirtualTableScenario.Open);
    }

    @Test
    public void HondoOhnakaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("hondo").getBlueprint();
        assertEquals("Hondo Ohnaka", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(Species.WEEQUAY, card.getSpecies());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ALIEN);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_5);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GANGSTER);
            add(Keyword.LEADER);
            add(Keyword.PIRATE);
        }});
    }

    /** May the pending Dark Side choice from a card pile be made with this card? */
    private boolean DSMayChoose(VirtualTableScenario scn, PhysicalCardImpl card) {
        var shown = scn.DSGetADParamAsList("blueprintId");
        var selectable = scn.DSGetADParamAsList("selectable");
        for (int i = 0; i < shown.size(); ++i) {
            if (shown.get(i).equals(card.getBlueprintId(true)) && selectable.get(i).equals("true"))
                return true;
        }
        return false;
    }

    /** Battle destinies that Dark Side draws at the site with these characters. */
    private int BattleDestinies(VirtualTableScenario scn, String... characters) {
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        for (String character : characters)
            scn.MoveCardsToLocation(site, scn.GetDSCard(character));
        scn.MoveCardsToLocation(site, scn.GetLSCard("solo"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(3);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site);
        scn.PassAllResponses();
        return scn.GetDSBattleDestinyCount();
    }

    @Test
    public void HondoOhnakaDrawsOneBattleDestinyOnlyIfUnableToOtherwise() {
        assertEquals(1, BattleDestinies(GetScenario(), "hondo"));
        assertEquals(1, BattleDestinies(GetScenario(), "hondo", "aurra"));
        assertEquals(0, BattleDestinies(GetScenario(), "fett"));
    }

    private float DeployCost(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getDeployCost(scn.gameState(), card);
    }

    private void AssertWeequays(VirtualTableScenario scn, boolean helped) {
        var hunter = scn.GetDSCard("hunter");
        var hondo = scn.GetDSCard("hondo");
        var guard = scn.GetDSCard("guard");
        assertEquals(helped ? 3 : 4, DeployCost(scn, guard), scn.epsilon);
        assertEquals(helped ? 3 : 2, scn.GetPower(hunter));
        assertEquals(helped ? 5 : 3, scn.GetForfeit(hunter));
        assertEquals(4, scn.GetPower(scn.GetDSCard("fett")));
        assertEquals(6, scn.GetForfeit(scn.GetDSCard("fett")));
        assertEquals(4, scn.game().getModifiersQuerying().getPower(scn.gameState(), hondo), scn.epsilon);
    }

    @Test
    public void HondoOhnakaHelpsYourOtherWeequaysOnlyAtAudienceChamber() {
        var scn = GetScenario();
        var hondo = scn.GetDSCard("hondo");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("chamber"));
        scn.MoveCardsToDSHand(scn.GetDSCard("guard"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("hunter"), scn.GetDSCard("fett"), hondo);
        AssertWeequays(scn, false);
        scn.MoveCardsToLocation(scn.GetDSCard("chamber"), hondo);
        AssertWeequays(scn, true);
    }

    @Test
    public void HondoOhnakaHelpsYourOtherWeequaysWhileStackedOnYourObjective() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("objective"));
        scn.MoveCardsToDSHand(scn.GetDSCard("guard"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("hunter"), scn.GetDSCard("fett"));
        scn.StackCardsOn(scn.GetDSCard("objective"), scn.GetDSCard("hondo"));
        AssertWeequays(scn, true);
    }

    @Test
    public void HondoOhnakaDeploysAurraSlaveOneOrKowakianFromReserveDeckOncePerGame() {
        var scn = GetScenario();
        var hondo = scn.GetDSCard("hondo");
        var site = scn.GetDSStartingLocation();
        var crumb = scn.GetDSCard("crumb");
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("chamber"));
        scn.MoveCardsToLocation(site, hondo);
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToBottomOfDSReserveDeck(crumb, scn.GetDSCard("aurra"), scn.GetDSCard("slave"), scn.GetDSCard("fett"));
        scn.EnsureDSForcePile(9);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(hondo, "Deploy card from Reserve Deck");
        assertTrue(DSMayChoose(scn, crumb));
        assertTrue(DSMayChoose(scn, scn.GetDSCard("aurra")));
        assertFalse(DSMayChoose(scn, scn.GetDSCard("fett")));
        scn.DSChooseCard(crumb);
        scn.DSChooseCard(site);
        scn.PassAllResponses();
        assertAtLocation(site, crumb);
        assertEquals(force - 1, scn.GetDSForcePileCount());
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(hondo, "Deploy card from Reserve Deck"));
    }
}
