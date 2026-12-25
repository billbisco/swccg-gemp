package com.gempukku.swccgo.cards.set1.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1_209_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("alter", "1_71");
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("keeg", "1_209");
                    put("trooper", "1_194");
                    put("pilot", "1_180");
                    put("droid", "1_163");
                    put("black3", "1_300");
                    put("dantooine", "1_282");
                    put("waters", "1_227");
                }}
        );
    }

    @Test
    public void BanissKeegStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("keeg").getBlueprint();

        assertEquals("Baniss Keeg", card.getTitle());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    @Test
    public void BanissKeegGivesNonPilotPilotSkillAndAddsTwoToPower() {
        var scn = GetScenario();
        var keeg = scn.GetDSCard("keeg");
        var trooper = scn.GetDSCard("trooper");
        var pilot = scn.GetDSCard("pilot");
        var droid = scn.GetDSCard("droid");
        var black3 = scn.GetDSCard("black3");
        var dantooine = scn.GetDSCard("dantooine");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        //test1: not a droid
        //test2: gains pilot skill and adds 2 to power of what the character pilots
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, black3);
        scn.MoveCardsToLocation(dsSite, trooper, droid);
        scn.MoveCardsToDSHand(keeg);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(Filters.pilot.accepts(scn.game(), trooper));
        scn.DSDeployCard(keeg);
        scn.DSChooseCard(trooper);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(trooper, keeg)); //test1
        assertTrue(Filters.pilot.accepts(scn.game(), trooper)); //test2
        scn.BoardAsPilot(black3, trooper);
        assertEquals(1 + 2, scn.GetPower(black3)); //test2
    }

    @Test
    public void BanissKeegAddsOneToPowerOfAnythingYourPilotPilots() {
        var scn = GetScenario();
        var keeg = scn.GetDSCard("keeg");
        var pilot = scn.GetDSCard("pilot");
        var droid = scn.GetDSCard("droid");
        var black3 = scn.GetDSCard("black3");
        var dantooine = scn.GetDSCard("dantooine");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, black3);
        scn.MoveCardsToLocation(dsSite, droid);
        scn.BoardAsPilot(black3, pilot);
        assertEquals(1 + 2, scn.GetPower(black3));
        scn.MoveCardsToDSHand(keeg);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(keeg);
        scn.DSChooseCard(pilot);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(pilot, keeg));
        assertEquals(1 + 2 + 1, scn.GetPower(black3));
    }

    @Test
    public void BanissKeegIsImmuneToAlter() {
        var scn = GetScenario();
        var alter = scn.GetLSCard("alter");
        var luke = scn.GetLSCard("luke");
        var keeg = scn.GetDSCard("keeg");
        var pilot = scn.GetDSCard("pilot");
        var waters = scn.GetDSCard("waters");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, pilot, luke);
        scn.AttachCardsTo(pilot, keeg);
        scn.MoveCardsToLSHand(alter);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSActivateForceCheat(3);
        assertFalse(scn.LSCardPlayAvailable(alter));
        scn.AttachCardsTo(dsSite, waters);
        scn.SkipToPhase(Phase.DEPLOY);
        assertTrue(scn.LSCardPlayAvailable(alter));
    }
}
