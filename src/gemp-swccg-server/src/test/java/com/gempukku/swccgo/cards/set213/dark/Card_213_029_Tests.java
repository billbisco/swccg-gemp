package com.gempukku.swccgo.cards.set213.dark;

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
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Malachor: Sith Temple Entrance */
public class Card_213_029_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("kanan", "203_6"); // Kanan Jarrus
                    put("anakin", "200_2"); // Anakin Skywalker, Padawan Learner
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("card", "213_29"); // Malachor: Sith Temple Entrance
                    put("inquisitor", "210_46"); // The Grand Inquisitor
                    put("vader", "1_168"); // Darth Vader
                    put("trooper", "1_194"); // Stormtrooper
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void MalachorSithTempleEntranceStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Malachor: Sith Temple Entrance", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DARK_FORCE);
            add(Icon.UNDERGROUND);
            add(Icon.INTERIOR_SITE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.LIGHT_FORCE);
            add(Icon.VIRTUAL_SET_13);
        }});
        assertEquals(List.of(2, 1), List.of(card.getIconCount(Icon.DARK_FORCE), card.getIconCount(Icon.LIGHT_FORCE)));
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void MalachorSithTempleEntranceDeploysPadawanExceptAnakinFromReserveDeckOncePerGame() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.SkipToLSTurn();
        scn.EnsureLSForcePile(6);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("kanan"), scn.GetLSCard("anakin"), scn.GetLSCard("luke"));
        scn.LSUseCardAction(scn.GetDSCard("card"), "Padawan");
        scn.PassAllResponses();
        assertEquals(1, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("kanan"));
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSCard("card"), scn.GetLSCard("kanan"));
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("kanan"));
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void MalachorSithTempleEntranceLetsYouInitiateBattlesHereForFree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.SkipToPhase(Phase.BATTLE);
        int force = scn.GetDSForcePileCount();
        scn.DSInitiateBattle(scn.GetDSCard("card"));
        assertEquals(force, scn.GetDSForcePileCount());
    }

    private int GetForceToDeployInquisitor(boolean occupied) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetDSCard("card"));
        if (occupied) scn.MoveCardsToLocation(scn.GetDSCard("card"), scn.GetDSCard("trooper"));
        scn.MoveCardsToDSHand(scn.GetDSCard("inquisitor"));
        scn.EnsureDSForcePile(7);
        scn.SkipToPhase(Phase.DEPLOY);
        int force = scn.GetDSForcePileCount();
        scn.DSDeployCard(scn.GetDSCard("inquisitor"));
        scn.DSChooseCard(scn.GetDSCard("card"));
        scn.PassAllResponses();
        return force - scn.GetDSForcePileCount();
    }

    @Test
    public void MalachorSithTempleEntranceMakesInquisitorsDeployForOneLessUnlessYouOccupy() {
        assertEquals(5 - 1, GetForceToDeployInquisitor(false));
        assertEquals(5, GetForceToDeployInquisitor(true));
    }
}
