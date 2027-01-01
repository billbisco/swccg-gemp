package com.gempukku.swccgo.cards.set200.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static org.junit.Assert.assertEquals;

public class Card_200_021_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "200_21");
                    put("blaster", "1_152");
                    put("speeder", "3_67");
                    put("obi", "1_21");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("warrior", "1_194");
                    put("blasterDS", "1_317");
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
    public void LukeSkywalkerRebelScoutStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("luke").getBlueprint();

        assertEquals("Luke Skywalker, Rebel Scout", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(6, card.getPower(), scn.epsilon);
        assertEquals(6, card.getAbility(), scn.epsilon);
        assertEquals(6, card.getDeployCost(), scn.epsilon);
        assertEquals(9, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VIRTUAL_SET_0);
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
            add(Icon.REFLECTIONS_II);
            add(Icon.DEATH_STAR_II);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SCOUT);
        }});
    }

    @Test
    public void LukeSkywalkerRebelScoutIsPowerPlusOneForEachDarkJediHere() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var vader = scn.GetDSCard("vader");
        var warrior = scn.GetDSCard("warrior");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, luke, warrior);
        assertEquals(6, scn.GetPower(luke));
        assertEquals(6, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), luke), scn.epsilon);
        scn.MoveCardsToLocation(dsSite, vader);
        assertEquals(7, scn.GetPower(luke));
    }

    @Test
    public void LukeSkywalkerRebelScoutAddsTwoToPowerOfAnythingPiloted() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var speeder = scn.GetLSCard("speeder");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, speeder);
        scn.BoardAsPilot(speeder, luke);
        assertEquals(5, scn.GetPower(speeder));
    }

    @Test
    public void LukeSkywalkerRebelScoutMakesOpponentUseOneMoreForceToFireAWeaponAtSameSite() {
        var scn = GetScenario();
        var luke = scn.GetLSCard("luke");
        var warrior = scn.GetDSCard("warrior");
        var blasterDS = scn.GetDSCard("blasterDS");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, luke, warrior);
        scn.AttachCardsTo(warrior, blasterDS);
        scn.DSActivateForceCheat(4);
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(dsSite);
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(blasterDS, "Fire");
        scn.DSChooseCard(luke);
        scn.PassAllResponses();
        assertEquals(force - 2, scn.GetDSForcePileCount());
    }

    private VirtualTableScenario DrawLukeForBattleDestiny() {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard("obi"), scn.GetDSCard("warrior"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(site);
        scn.PrepareLSDestiny(3);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("luke"));
        scn.SkipToPowerSegment();
        scn.LSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        return scn;
    }

    @Test
    public void LukeSkywalkerRebelScoutMayBeTakenIntoHandWhenDrawnForDestinyToRedraw() {
        var scn = DrawLukeForBattleDestiny();
        scn.DSPass();
        scn.LSUseCardAction(scn.GetLSCard("luke"), "Take into hand and cause re-draw");
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("luke"));
        assertEquals(3, scn.GetLSTotalDestiny());
    }
}
