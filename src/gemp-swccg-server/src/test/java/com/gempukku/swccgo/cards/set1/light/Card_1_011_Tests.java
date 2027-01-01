package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_1_011_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("han", "1_11");
                    put("falcon", "1_143");
                    put("kessel", "1_126");
                    put("xwing", "1_141");
                    put("trooper", "1_28");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("tie", "1_304");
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
    public void HanSoloStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("han").getBlueprint();

        assertEquals("Han Solo", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.R1, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.PILOT);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.SMUGGLER);
            add(Keyword.GAMBLER);
            add(Keyword.PIRATE);
        }});
    }

    private float Maneuver(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getManeuver(scn.gameState(), card);
    }

    private int battleDestinyPiloting(VirtualTableScenario scn, String ship, int maneuverBonus) {
        var han = scn.GetLSCard("han");
        var kessel = scn.GetLSCard("kessel");
        var tie = scn.GetDSCard("tie");
        var starship = scn.GetLSCard(ship);

        scn.StartGame();
        scn.MoveLocationToTable(kessel);
        scn.MoveCardsToLocation(kessel, starship, tie);
        scn.BoardAsPilot(starship, han);
        assertEquals(starship.getBlueprint().getPower() + 2, scn.GetPower(starship), scn.epsilon);
        assertEquals(starship.getBlueprint().getManeuver() + maneuverBonus, Maneuver(scn, starship), scn.epsilon);
        scn.StartBattleAndSkipToWeaponsSegment(kessel);
        return scn.GetLSBattleDestinyCount();
    }

    @Test
    public void HanSoloAddsManeuverAndDrawsBattleDestinyOnlyWhenPilotingFalcon() {
        var scn = GetScenario();
        assertEquals(1, battleDestinyPiloting(scn, "falcon", 2));
        assertEquals(0, battleDestinyPiloting(GetScenario(), "xwing", 0));
    }

    @Test
    public void HanSoloCancelsAndRedrawsYourBattleDestinyOnceForOneForce() {
        var scn = GetScenario();
        var han = scn.GetLSCard("han");
        var trooper = scn.GetLSCard("trooper");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, han, trooper, vader);
        scn.LSActivateForceCheat(3);
        scn.StartBattleAndSkipToWeaponsSegment(site);
        scn.SkipToPowerSegment();
        scn.PrepareLSDestiny(6);
        scn.PrepareLSDestiny(1);
        scn.PassResponses("BEFORE_BATTLE_DESTINY_DRAWS");
        scn.LSChooseYes();
        scn.PassResponses("COST_TO_DRAW_DESTINY_CARD");
        scn.PassResponses("ABOUT_TO_DRAW_DESTINY_CARD");
        scn.DSPass();
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(han, "re-draw");
        scn.PassAllResponses();
        if (scn.DSDecisionAvailable("Do you want to draw")) {
            scn.DSChooseNo();
        }
        assertEquals(6, scn.GetLSTotalDestiny());
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }
}
