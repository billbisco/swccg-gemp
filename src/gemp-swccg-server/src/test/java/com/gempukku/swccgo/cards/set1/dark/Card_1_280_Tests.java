package com.gempukku.swccgo.cards.set1.dark;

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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_1_280_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("obiwan", "1_21");
                    put("luke", "1_19");
                    put("lightsaber", "1_155");
                    put("retrieval", "1_107");
                }},
                new HashMap<>() {{
                    put("powers", "1_280");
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
    public void YourPowersAreWeakOldManStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("powers").getBlueprint();

        assertEquals("Your Powers Are Weak, Old Man", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.R1, card.getRarity());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void YourPowersAreWeakOldManAddsOneBattleDestinyWhenVaderBattlesObiWan() {
        var scn = GetScenario();
        var powers = scn.GetDSCard("powers");
        var vader = scn.GetDSCard("vader");
        var obiwan = scn.GetLSCard("obiwan");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, vader, obiwan);
        scn.MoveCardsToDSHand(powers);
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, site);
        int draws = scn.GetDSBattleDestinyCount();
        scn.DSPlayCard(powers, "Add one battle destiny");
        scn.PassAllResponses();
        assertEquals(draws + 1, scn.GetDSBattleDestinyCount());
        assertInZone(Zone.LOST_PILE, powers);
    }

    @Test
    public void YourPowersAreWeakOldManDoesNothingInBattleWithoutObiWan() {
        var scn = GetScenario();
        var powers = scn.GetDSCard("powers");
        var vader = scn.GetDSCard("vader");
        var luke = scn.GetLSCard("luke");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, vader, luke);
        scn.MoveCardsToDSHand(powers);
        scn.StartBattleAndSkipToWeaponsSegment(VirtualTableScenario.DS, site);
        assertFalse(scn.DSCardPlayAvailable(powers));
    }

    @Test
    public void YourPowersAreWeakOldManCancelsJediLightsaberOnTable() {
        var scn = GetScenario();
        var powers = scn.GetDSCard("powers");
        var luke = scn.GetLSCard("luke");
        var lightsaber = scn.GetLSCard("lightsaber");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), luke);
        scn.AttachCardsTo(luke, lightsaber);
        scn.MoveCardsToDSHand(powers);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.DSPlayCard(powers, "Jedi Lightsaber");
        scn.DSChooseCard(lightsaber);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, lightsaber, powers);
    }

    @Test
    public void YourPowersAreWeakOldManCancelsReturnOfAJediAsItIsPlayed() {
        var scn = GetScenario();
        var powers = scn.GetDSCard("powers");
        var obiwan = scn.GetLSCard("obiwan");
        var retrieval = scn.GetLSCard("retrieval");

        scn.StartGame();
        scn.MoveCardsToBottomOfLSReserveDeck(obiwan);
        scn.MoveCardsToLSHand(retrieval);
        scn.MoveCardsToDSHand(powers);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSPlayCard(retrieval);
        scn.PassForceUseResponses();
        scn.DSPlayCard(powers);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, retrieval, powers);
        assertInZone(Zone.RESERVE_DECK, obiwan);
    }
}
