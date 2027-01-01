package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Force Push (V) */
public class Card_200_120_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("obiwan", "1_21"); // Obi-Wan Kenobi
                    put("leia", "1_17"); // Leia Organa
                }},
                new HashMap<>() {{
                    put("card", "200_120"); // Force Push
                    put("vader", "1_168"); // Darth Vader
                    put("maul", "11_54"); // Darth Maul
                    put("trooper", "1_194"); // Stormtrooper
                    put("evax", "2_98"); // Officer Evax
                    put("tarkin", "15_162"); // Governor Tarkin
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ForcePushStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Force Push", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_0);
            add(Icon.REFLECTIONS_III);
            add(Icon.EPISODE_I);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    private VirtualTableScenario GetBattle(String... dark) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetLSCard("leia"));
        for (String character : dark) scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(character));
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        return scn;
    }

    @Test
    public void ForcePushExcludesDarkJediAndCharacterOfEqualOrLesserAbilityForTwoForce() {
        var scn = GetBattle("vader", "trooper");
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(scn.GetDSCard("card"), "Exclude");
        scn.DSChooseCard(scn.GetDSCard("vader"));
        scn.DSChooseCard(scn.GetLSCard("luke"));
        scn.PassAllResponses();
        assertFalse(scn.IsParticipatingInBattle(scn.GetLSCard("luke")));
        assertFalse(scn.IsParticipatingInBattle(scn.GetDSCard("vader")));
        assertTrue(scn.IsParticipatingInBattle(scn.GetLSCard("leia")));
        assertTrue(scn.IsParticipatingInBattle(scn.GetDSCard("trooper")));
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    @Test
    public void ForcePushNeedsDarkJediToExclude() {
        assertFalse(GetBattle("tarkin").DSActionAvailable("Exclude"));
    }

    @Test
    public void ForcePushExchangesTwoCardsFromHandForCardFromForcePileOncePerGame() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSHand(scn.GetDSCard("card"), scn.GetDSCard("evax"), scn.GetDSCard("tarkin"));
        scn.MoveCardsToTopOfOwnForcePile(scn.GetDSCard("maul"));
        scn.SkipToPhase(Phase.CONTROL);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayCard(scn.GetDSCard("card"), "Exchange");
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("maul"));
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSCard("evax"));
        scn.PassAllResponses();
        assertInHand(scn.GetDSCard("maul"));
        assertInZone(Zone.FORCE_PILE, scn.GetDSCard("evax"));
        assertEquals(1, scn.GetDSHandCount());
        assertEquals(force + 1, scn.GetDSForcePileCount());
        scn.MoveCardsToDSHand(scn.GetDSCard("card"), scn.GetDSCard("trooper"));
        scn.LSPass();
        assertFalse(scn.DSCardPlayAvailable(scn.GetDSCard("card")));
    }
}
