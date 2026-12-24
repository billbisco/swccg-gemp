package com.gempukku.swccgo.cards.set1116.dark;

import com.gempukku.swccgo.common.*;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.*;
import static org.junit.Assert.*;

public class Card_1116_062_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("obiwan", "1_21");
                }},
                new HashMap<>() {{
                    put("anger", "1116_62");
                    put("powers", "1_280");
                    put("vader", "1_168");
                    put("saber", "1_324");
                    put("trooper", "1_194");
                    put("rifle", "1_312");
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
    public void ReleaseYourAngerStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("anger").getBlueprint();

        assertEquals("Release Your Anger", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
}});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_16, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void ReleaseYourAngerTakesYourPowersAreWeakOldManIntoHand() {
        var scn = GetScenario();
        var anger = scn.GetDSCard("anger");
        var powers = scn.GetDSCard("powers");

        scn.StartGame();
        scn.MoveCardsToDSHand(anger);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfDSReserveDeck(powers);

        assertTrue(scn.DSCardPlayAvailable(anger, "Take Your Powers Are Weak, Old Man into hand"));
        scn.DSPlayCard(anger, "Take Your Powers Are Weak, Old Man into hand");
        scn.PassAllResponses();
        scn.PassCardAndForceUseResponses();
        scn.DSChooseCard(powers);
        scn.PassAllResponses();
        assertInHand(powers);
        assertInZone(Zone.USED_PILE, anger);
    }

    /** Passes optional responses until the card has one to offer the player. */
    private boolean Offered(VirtualTableScenario scn, String player, PhysicalCardImpl card) {
        for (int i = 0; i < 30 && scn.GetCurrentDecision().getText().toLowerCase().contains("optional response"); i++) {
            if (scn.GetDecidingPlayer().equals(player) && scn.ActionAvailable(player, card, null))
                return true;
            scn.PlayerPass(scn.GetDecidingPlayer());
        }
        return false;
    }

    @Test
    public void ReleaseYourAngerIsDestinyPlusTwoForWeaponDestinyOnly() {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        var anger = scn.GetDSCard("anger");
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetDSCard("trooper"), scn.GetLSCard("obiwan"));
        scn.AttachCardsTo(scn.GetDSCard("trooper"), scn.GetDSCard("rifle"));
        scn.DSActivateForceCheat(3);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.MoveCardsToTopOfDSReserveDeck(anger);
        scn.DSUseCardAction(scn.GetDSCard("rifle"), "Fire");
        scn.DSChooseCard(scn.GetLSCard("obiwan"));
        scn.PassAllResponses();
        assertTrue(scn.GetLSCard("obiwan").isHit());
        scn.MoveCardsToTopOfDSReserveDeck(anger);
        scn.SkipToEndOfPowerSegment(true);
        // Vader adds 1 to battle destiny
        assertEquals(5, scn.GetDSTotalDestiny());
    }

    private VirtualTableScenario VaderForfeited(boolean armed) {
        var scn = GetScenario();
        scn.StartGame();
        var site = scn.GetDSStartingLocation();
        scn.MoveCardsToLocation(site, scn.GetDSCard("vader"), scn.GetDSCard("trooper"), scn.GetLSCard("luke"), scn.GetLSCard("obiwan"));
        if (armed)
            scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("saber"));
        scn.MoveCardsToDSHand(scn.GetDSCard("anger"));
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.SkipToDamageSegment(false);
        scn.DSPayBattleDamageFromCardInPlay(scn.GetDSCard("vader"));
        if (armed)
            scn.DSChooseCard(scn.GetDSCard("vader"));
        return scn;
    }

    private void TakeBack(String card) {
        var scn = VaderForfeited(true);
        assertTrue(Offered(scn, scn.DS, scn.GetDSCard("anger")));
        scn.DSPlayCard(scn.GetDSCard("anger"), "character or lightsaber");
        scn.PassAllResponses();
        System.out.println("DBGv "+scn.DescribeDecision(scn.GetDecidingPlayer()));
        scn.DSPayForceLossFromReserveDeck();
        scn.PassAllResponses();
        assertEquals(2, scn.DSGetSelectableCount());
        scn.DSChooseCard(scn.GetDSCard(card));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard(card));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("anger"));
    }

    @Test
    public void ReleaseYourAngerTakesLostCharacterBackIntoHand() {
        TakeBack("vader");
    }

    @Test
    public void ReleaseYourAngerTakesLostCharactersLightsaberBackIntoHand() {
        TakeBack("saber");
    }

    @Test
    public void ReleaseYourAngerNeedsTheLostCharacterToHaveBeenArmed() {
        var scn = VaderForfeited(false);
        assertFalse(Offered(scn, scn.DS, scn.GetDSCard("anger")));
    }
}
