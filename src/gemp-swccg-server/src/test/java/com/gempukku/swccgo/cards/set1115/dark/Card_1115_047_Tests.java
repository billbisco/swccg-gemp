package com.gempukku.swccgo.cards.set1115.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1115_047_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obiwan", "1_21"); // ability 6
                    put("yoda", "4_2"); // ability 7
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("push", "1115_47");
                    put("push2", "1115_47");
                    put("vader", "1_168"); // ability 6
                    put("tarkin", "1_179");
                    put("a", "1_194");
                    put("b", "1_194");
                    put("c", "1_194");
                    put("d", "1_194");
                    put("device", "1_201");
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
    public void ForcePushStatsIconsAndLoreAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("push").getBlueprint();

        assertEquals("Force Push", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.OUT_OF_PLAY, card.getCardSubtype());
        assertEquals("A fully-trained Sith warrior has more weapons at his disposal than just a lightsaber.", card.getLore());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_15, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    private VirtualTableScenario battle(String darkCharacter, String lightCharacter, int darkForce) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard(darkCharacter), scn.GetDSCard("a"), scn.GetLSCard(lightCharacter));
        scn.MoveCardsToDSHand(scn.GetDSCard("push"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.EnsureDSForcePile(darkForce + 1);
        scn.DrainDSForcePileTo(darkForce + 1);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSInitiateBattle(site); // uses 1 Force
        scn.PassAllResponses();
        assertTrue(scn.AwaitingDSWeaponsSegmentActions());
        assertEquals(darkForce, scn.GetDSForcePileCount());
        return scn;
    }

    @Test
    public void ForcePushUsesTwoForceToExcludeDarkJediAndCharacterOfEqualAbilityAndGoesOutOfPlay() {
        var scn = battle("vader", "obiwan", 2);
        var push = scn.GetDSCard("push");
        var vader = scn.GetDSCard("vader");
        var obiwan = scn.GetLSCard("obiwan");
        scn.DSPlayCard(push, "Exclude characters from battle");
        assertTrue(scn.DSHasCardChoiceNotAvailable(scn.GetDSCard("a")));
        scn.DSChooseCard(vader);
        scn.DSChooseCard(obiwan);
        scn.PassAllResponses();
        assertFalse(scn.IsParticipatingInBattle(vader));
        assertFalse(scn.IsParticipatingInBattle(obiwan));
        assertAtLocation(scn.GetDSStartingLocation(), vader, obiwan);
        assertEquals(0, scn.GetDSForcePileCount());
        assertInZone(Zone.OUT_OF_PLAY, push);
    }

    @Test
    public void ForcePushMayNotExcludeWithOnlyOneForce() {
        var scn = battle("vader", "obiwan", 1);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("push"), "Exclude"));
    }

    @Test
    public void ForcePushMayNotExcludeCharacterOfGreaterAbility() {
        var scn = battle("vader", "yoda", 4);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("push"), "Exclude"));
    }

    @Test
    public void ForcePushMayNotExcludeWithoutYourDarkJediInBattle() {
        var scn = battle("tarkin", "trooper", 4);
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("push"), "Exclude"));
    }

    private void exchange(VirtualTableScenario scn, String push, String first, String second, PhysicalCardImpl fromForcePile) {
        scn.DSPlayCard(scn.GetDSCard(push), "Exchange cards with card in Force Pile");
        scn.PassAllResponses();
        scn.DSChooseCard(fromForcePile);
        scn.DSChooseCard(scn.GetDSCard(first));
        scn.DSChooseCard(scn.GetDSCard(second));
        scn.PassAllResponses();
    }

    @Test
    public void ForcePushExchangesTwoCardsFromHandWithOneCardFromForcePile() {
        var scn = GetScenario();
        var push = scn.GetDSCard("push");
        var device = scn.GetDSCard("device");
        scn.StartGame();
        scn.MoveCardsToDSHand(push, scn.GetDSCard("a"), scn.GetDSCard("b"), scn.GetDSCard("c"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSForcePile(device);
        int force = scn.GetDSForcePileCount();
        exchange(scn, "push", "a", "b", device);
        assertInHand(device, scn.GetDSCard("c"));
        assertInZone(Zone.FORCE_PILE, scn.GetDSCard("a"), scn.GetDSCard("b"));
        assertEquals(force + 1, scn.GetDSForcePileCount());
        assertInZone(Zone.OUT_OF_PLAY, push);
    }

    @Test
    public void ForcePushMayNotExchangeWithOnlyOneOtherCardInHand() {
        var scn = GetScenario();
        var push = scn.GetDSCard("push");
        scn.StartGame();
        scn.MoveCardsToTopOfDSReserveDeck(scn.gameState().getHand(scn.DS).toArray(PhysicalCardImpl[]::new));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToDSHand(push, scn.GetDSCard("a"));
        assertEquals(2, scn.GetDSHandCount());
        assertFalse(scn.DSCardPlayAvailable(push));
    }

    @Test
    public void ForcePushSecondCopyMayBePlayedLaterInTheGame() {
        var scn = GetScenario();
        var device = scn.GetDSCard("device");
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("push"), scn.GetDSCard("a"), scn.GetDSCard("b"), scn.GetDSCard("c"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.MoveCardsToTopOfDSForcePile(device);
        exchange(scn, "push", "a", "b", device);

        scn.SkipToLSTurn();
        scn.MoveCardsToDSHand(scn.GetDSCard("push2"), scn.GetDSCard("a"), scn.GetDSCard("c"), scn.GetDSCard("d"));
        scn.MoveCardsToTopOfDSForcePile(device);
        scn.SkipToDSTurn(Phase.CONTROL);
        exchange(scn, "push2", "c", "d", device);
        assertInHand(device);
        assertInZone(Zone.OUT_OF_PLAY, scn.GetDSCard("push"), scn.GetDSCard("push2"));
    }
}
