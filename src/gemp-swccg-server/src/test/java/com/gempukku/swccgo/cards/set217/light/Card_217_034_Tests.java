package com.gempukku.swccgo.cards.set217.light;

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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Endor: Anakin's Funeral Pyre */
public class Card_217_034_Tests {
    private static final StartingSetup RISE_OF_SKYWALKER = new StartingSetup() {
        @Override
        public HashMap<String, String> Cards() { return new HashMap<>(); }

        @Override
        public void Setup(VirtualTableScenario scn) {
            scn.LSChooseCard(scn.GetLSCard("rise"));
        }
    };

    private VirtualTableScenario GetStarted() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("family", "217_50"); // The Force Is Strong In My Family
                    put("rise", "217_51"); // The Rise Of Skywalker
                    put("father", "202_5"); // Like My Father Before Me
                }},
                new HashMap<>(),
                30, 30, StartingSetup.LSStartingLocation("217_34"), StartingSetup.DefaultDSGroundLocation,
                RISE_OF_SKYWALKER, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "217_34"); // Endor: Anakin's Funeral Pyre
                    put("communing", "216_24"); // Communing
                    put("anakin", "216_21"); // Anakin Skywalker, Jedi Knight
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void EndorAnakinsFuneralPyreStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Endor: Anakin's Funeral Pyre", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(0, card.getDestiny(), VirtualTableScenario.epsilon);
        assertEquals(CardSubtype.SITE, card.getCardSubtype());
        assertEquals(2, scn.GetLSIconsOnLocation(scn.GetLSCard("card")));
        assertEquals(0, scn.GetDSIconsOnLocation(scn.GetLSCard("card")));
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.SKYWALKER);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.VIRTUAL_SET_17);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void EndorAnakinsFuneralPyreDeploysLikeMyFatherBeforeMeWhenIHaveItChosen() {
        var scn = GetStarted();
        scn.StartGame();
        for (int i = 0; i < 20 && !scn.LSDecisionAvailable("Activate") && !scn.AwaitingDSActivatePhaseActions(); i++) {
            if (scn.LSChoiceAvailable("I Have It")) scn.LSChoose("I Have It");
            else if (scn.LSGetSelectableCount() > 0) scn.LSChooseCard(scn.GetLSCard("father"));
            else scn.PlayerPass(scn.GetDecidingPlayer());
        }
        assertInZone(Zone.SIDE_OF_TABLE, scn.GetLSCard("father"));
    }

    @Test
    public void EndorAnakinsFuneralPyreLetsLightSideInitiateBattlesFreeWhileAnakinCommuning() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToSideOfTable(scn.GetLSCard("communing"));
        scn.StackCardsOn(scn.GetLSCard("communing"), scn.GetLSCard("anakin"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("luke"), scn.GetDSCard("vader"));
        scn.SkipToLSTurn(Phase.BATTLE);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(scn.GetDSStartingLocation(), "Initiate battle for free");
        scn.PassAllResponses();
        assertTrue(scn.IsActiveBattle());
        assertEquals(force, scn.GetLSForcePileCount());
    }
}
