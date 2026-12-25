package com.gempukku.swccgo.cards.set210.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Ahch-To: Saddle */
public class Card_210_001_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "210_1"); // Ahch-To: Saddle
                    put("skywalker", "1_19"); // Luke Skywalker
                    put("vii", "210_20"); // Luke Skywalker, The Last Jedi
                    put("rebel", "1_28"); // Rebel Trooper
                    put("han", "1_11"); // Han Solo
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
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
    public void SaddleStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Ahch-To: Saddle", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(ExpansionSet.SET_10, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_10);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.EPISODE_VII);
            add(Icon.LIGHT_FORCE);
        }});
        assertEquals(0, scn.GetDSIconsOnLocation(scn.GetLSCard("card")));
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("card")));
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void SaddleDeploysEpisodeSevenLukeHereFromReserveDeck() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");
        var skywalker = scn.GetLSCard("skywalker");
        var vii = scn.GetLSCard("vii");

        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.EnsureLSForcePile(8);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(vii, skywalker);
        scn.LSUseCardAction(card, "Reserve Deck");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(vii);
        scn.PassAllResponses();
        assertAtLocation(card, vii);
    }

    @Test
    public void SaddleLowersOpponentsTotalPowerByTwoInBattleElsewhereWhileLukeAloneHere() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");

        StartBattleElsewhere(scn, false);
        int power = scn.GetDSTotalPower();
        scn.LSUseCardAction(card, "Reduce");
        scn.PassAllResponses();
        assertEquals(power - 2, scn.GetDSTotalPower());
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(card));
    }

    @Test
    public void SaddleDoesNotLowerPowerWhenLukeIsNotAloneHere() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card");

        StartBattleElsewhere(scn, true);
        assertFalse(scn.LSCardActionAvailable(card));
    }

    private void StartBattleElsewhere(VirtualTableScenario scn, boolean withCompanion) {
        var card = scn.GetLSCard("card");
        var dsSite = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(card);
        scn.MoveCardsToLocation(card, scn.GetLSCard("skywalker"));
        if (withCompanion)
            scn.MoveCardsToLocation(card, scn.GetLSCard("rebel"));
        scn.MoveCardsToLocation(dsSite, scn.GetLSCard("han"), scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dsSite);
    }
}
