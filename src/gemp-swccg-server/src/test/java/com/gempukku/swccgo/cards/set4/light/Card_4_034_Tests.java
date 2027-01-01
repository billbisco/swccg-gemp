package com.gempukku.swccgo.cards.set4.light;

import com.gempukku.swccgo.common.CardSubtype;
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
import static org.junit.Assert.assertTrue;

public class Card_4_034_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("chewie", "2_3");
                    put("report", "4_34");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                    put("trooper", "1_194");
                    put("bossk", "4_92");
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
    public void ReportToLordVaderStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("report").getBlueprint();

        assertEquals("Report To Lord Vader", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.DAGOBAH, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.UTINNI, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DAGOBAH);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private float Forfeit(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getForfeit(scn.gameState(), card);
    }

    private void winBattleAndDeployReport(VirtualTableScenario scn) {
        var luke = scn.GetLSCard("luke");
        var chewie = scn.GetLSCard("chewie");
        var report = scn.GetLSCard("report");
        var vader = scn.GetDSCard("vader");
        var tarkin = scn.GetDSCard("tarkin");
        var trooper = scn.GetDSCard("trooper");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, luke, chewie, trooper);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader, tarkin);
        scn.MoveCardsToLSHand(report);
        scn.LSActivateForceCheat(3);
        scn.StartBattleAndSkipToWeaponsSegment(site);
        scn.SkipToDamageSegment(false);
        scn.LSDeployCard(report);
    }

    @Test
    public void ReportToLordVaderWeakensVaderAndTargetedImperialFromTheBattle() {
        var scn = GetScenario();
        var report = scn.GetLSCard("report");
        var vader = scn.GetDSCard("vader");
        var tarkin = scn.GetDSCard("tarkin");
        var trooper = scn.GetDSCard("trooper");

        winBattleAndDeployReport(scn);
        scn.LSChooseCard(vader);
        assertTrue(scn.LSHasCardChoiceNotAvailable(tarkin));
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();

        assertTrue(scn.IsAttachedTo(vader, report));
        assertEquals(2, scn.GetPower(vader));
        assertEquals(4, Forfeit(scn, vader), scn.epsilon);
        assertEquals(0, scn.GetPower(trooper));
        assertEquals(0, Forfeit(scn, trooper), scn.epsilon);
        assertEquals(4, scn.GetPower(tarkin));
    }
}
