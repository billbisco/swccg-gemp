package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Naboo: Battle Plains (Dark, printed) */
public class Card_12_170o_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("shield", "14_32"); // Gungan Energy Shield
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "12_170o"); // ?
                    put("tank", "14_121"); // Armored Attack Tank
                    put("trooper", "1_194"); // Stormtrooper
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void NabooBattlePlainsPrintedStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Naboo: Battle Plains", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetDSCard("card")));
        assertEquals(2, scn.GetDSIconsOnLocation(scn.GetDSCard("card")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.DARK_FORCE);
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void NabooBattlePlainsPrintedAddsTwoToPowerOfOwnTanksHereUnlessGunganEnergyShieldOnTable() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("tank"));
        scn.BoardAsPilot(scn.GetDSCard("tank"), scn.GetDSCard("vader"));
        int power = scn.GetPower(scn.GetDSCard("tank"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetDSCard("tank"), scn.GetDSCard("trooper"));
        assertEquals(power + 2, scn.GetPower(scn.GetDSCard("tank")));
        assertEquals(1, scn.GetPower(scn.GetDSCard("trooper")));
        scn.AttachCardsTo(scn.GetDSCard("card"), scn.GetLSCard("shield"));
        assertEquals(power, scn.GetPower(scn.GetDSCard("tank")));
    }

    @Test
    public void NabooBattlePlainsPrintedTakesGunganEnergyShieldIntoHandOncePerGame() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.SkipToLSTurn();
        scn.MoveCardsToBottomOfLSReserveDeck(scn.GetLSCard("shield"), scn.GetLSCard("luke"));
        scn.SkipToPhase(Phase.CONTROL);
        scn.LSUseCardAction(scn.GetDSCard("card"), "Take card into hand from Reserve Deck");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("shield"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("shield"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetDSCard("card")));
    }
}
