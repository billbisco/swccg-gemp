package com.gempukku.swccgo.cards.set216.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_216_005_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("sfoils", "7_75");
                    put("xwing", "1_146");
                    put("endor", "8_68");
                    put("planning", "221_6");
                }},
                new HashMap<>() {{
                    put("shield", "216_5");
                    put("tie", "1_304");
                    put("slave", "201_40");
                    put("boba", "5_91");
                    put("blaster", "1_317");
                }},
                20, 20,
                StartingSetup.DefaultLSSpaceSystem,
                StartingSetup.DefaultDSSpaceSystem,
                StartingSetup.NoLSStartingInterrupts,
                StartingSetup.NoDSStartingInterrupts,
                new StartingSetup() {
                    @Override
                    public HashMap<String, String> Cards() {
                        return new HashMap<>() {{
                            put("strikeTeam", "8_78");
                        }};
                    }

                    @Override
                    public void Setup(VirtualTableScenario scn) {
                    }
                },
                StartingSetup.NoDSShields,
                VirtualTableScenario.Open
        );
    }

    @Test
    public void CrossfireStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("shield").getBlueprint();

        assertEquals("Crossfire", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SET_16, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertEquals(0, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEFENSIVE_SHIELD);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEFENSIVE_SHIELD);
            add(Icon.REFLECTIONS_III);
            add(Icon.VIRTUAL_DEFENSIVE_SHIELD);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void CrossfireSuspendsSFoilsWhereYouHaveAWeaponOrManeuverMoreThanThree() {
        var scn = GetScenario();
        var sfoils = scn.GetLSCard("sfoils");
        var xwing = scn.GetLSCard("xwing");
        var shield = scn.GetDSCard("shield");
        var tie = scn.GetDSCard("tie");
        var slave = scn.GetDSCard("slave");
        var boba = scn.GetDSCard("boba");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(shield);
        scn.MoveCardsToLSSideOfTable(sfoils);
        scn.MoveCardsToLocation(dsSite, xwing, tie);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSUseCardAction(sfoils);
        scn.PassAllResponses();
        //the TIE Fighter has a maneuver of 3
        assertEquals(5, scn.GetPower(xwing));
        scn.MoveCardsToLocation(dsSite, slave);
        scn.BoardAsPilot(slave, boba);
        assertEquals(3, scn.GetPower(xwing));
        scn.MoveCardsToLocation(lsSite, slave);
        assertEquals(5, scn.GetPower(xwing));
    }

    @Test
    public void CrossfireKeepsForceGenerationAtOpponentsEndorUnlessTheyHaveAnEndorObjective() {
        var scn = GetScenario();
        var endor = scn.GetLSCard("endor");
        var planning = scn.GetLSCard("planning");
        var shield = scn.GetDSCard("shield");
        var strikeTeam = scn.GetLSCard("strikeTeam");

        scn.StartGame();
        scn.MoveLocationToTable(endor);
        scn.MoveCardsToLSSideOfTable(planning);
        assertEquals(0, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), endor, scn.DS), scn.epsilon);
        scn.MoveCardsToDSSideOfTable(shield);
        assertEquals(2, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), endor, scn.DS), scn.epsilon);
        scn.MoveCardsToLSSideOfTable(strikeTeam);
        scn.SkipToPhase(Phase.CONTROL);
        assertEquals(0, scn.game().getModifiersQuerying().getForceGenerationFromLocation(scn.gameState(), endor, scn.DS), scn.epsilon);
    }
}
