package com.gempukku.swccgo.cards.set211.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.logic.modifiers.ModifierType;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Ahch-To: Jedi Village */
public class Card_211_045_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "211_45");
                    put("luke", "1_19");
                    put("blaster", "1_152");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("rifle", "1_317");
                    put("sense", "1_267");
                    put("alter", "1_234");
                    put("vader", "1_168");
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation,
                StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields,
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void AhchToJediVillageStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Ahch-To: Jedi Village", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_11, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.LOCATION);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.LIGHT_FORCE);
            add(Icon.EXTERIOR_SITE);
            add(Icon.PLANET);
            add(Icon.EPISODE_VII);
            add(Icon.VIRTUAL_SET_11);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void AhchToJediVillageWhileLukeHereOpponentMustUseOneForceToFireWeapon() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetLSCard("trooper"));
        scn.AttachCardsTo(scn.GetDSCard("vader"), scn.GetDSCard("rifle"));
        scn.AttachCardsTo(scn.GetLSCard("trooper"), scn.GetLSCard("blaster"));
        assertEquals(0, scn.game().getModifiersQuerying().getExtraForceRequiredToFireWeapon(scn.game().getGameState(), scn.GetDSCard("rifle")));
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard("luke"));
        assertEquals(1, scn.game().getModifiersQuerying().getExtraForceRequiredToFireWeapon(scn.game().getGameState(), scn.GetDSCard("rifle")));
        assertEquals(0, scn.game().getModifiersQuerying().getExtraForceRequiredToFireWeapon(scn.game().getGameState(), scn.GetLSCard("blaster")));
    }

    @Test
    public void AhchToJediVillageWhileLukeHereDestinyDrawsForSenseAndAlterArePlusTwo() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("card"));
        assertTrue(scn.game().getModifiersQuerying().getModifiersAffectingCard(scn.game().getGameState(), ModifierType.EACH_DESTINY_DRAW_FOR_ACTION_SOURCE, scn.GetDSCard("sense")).isEmpty());
        scn.MoveCardsToLocation(scn.GetLSCard("card"), scn.GetLSCard("luke"));
        assertEquals(1, scn.game().getModifiersQuerying().getModifiersAffectingCard(scn.game().getGameState(), ModifierType.EACH_DESTINY_DRAW_FOR_ACTION_SOURCE, scn.GetDSCard("sense")).size());
        assertEquals(1, scn.game().getModifiersQuerying().getModifiersAffectingCard(scn.game().getGameState(), ModifierType.EACH_DESTINY_DRAW_FOR_ACTION_SOURCE, scn.GetDSCard("alter")).size());
        assertTrue(scn.game().getModifiersQuerying().getModifiersAffectingCard(scn.game().getGameState(), ModifierType.EACH_DESTINY_DRAW_FOR_ACTION_SOURCE, scn.GetDSCard("vader")).isEmpty());
    }
}
