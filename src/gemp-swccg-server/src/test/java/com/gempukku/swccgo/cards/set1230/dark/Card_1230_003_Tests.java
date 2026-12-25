package com.gempukku.swccgo.cards.set1230.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Persona;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1230_003_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("antilles", "7_83");
                    put("red9", "7_148");
                    put("red8", "7_147");
                    put("wedge", "2_23");
                    put("laser", "7_162");
                    put("pivot", "7_98");
                }},
                new HashMap<>() {{
                    put("yorr", "1230_3");
                    put("black3", "1_300");
                    put("ship", "1_301");
                    put("dantooine", "1_282");
                }},
                40, 40,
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
    public void CaptainYorrStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("yorr").getBlueprint();

        assertEquals("Captain Yorr", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.IMPERIAL);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>(List.of(Keyword.CAPTAIN)));
        scn.BlueprintPersonaCheck(card, new ArrayList<>() {{

        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.IMPERIAL);
            add(Icon.PILOT);
            add(Icon.DEATH_STAR_II);
            add(Icon.LEGACY_BLOCK_3);
        }});
        assertEquals(ExpansionSet.VIRTUAL_BLOCK_3, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
    }

    @Test
    public void CaptainYorrAddsThreeToStarfightersAndTwoToAnythingElse() {
        var scn = GetScenario();
        var yorr = scn.GetDSCard("yorr");
        var fighter = scn.GetDSCard("black3");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, fighter);
        scn.BoardAsPilot(fighter, yorr);
        assertEquals(4, scn.GetPower(fighter)); //1 printed
    }

    @Test
    public void CaptainYorrAddsTwoToPowerOfACapitalStarship() {
        var scn = GetScenario();
        var yorr = scn.GetDSCard("yorr");
        var ship = scn.GetDSCard("ship");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, ship);
        int withoutYorr = scn.GetPower(ship);
        scn.BoardAsPilot(ship, yorr);
        assertEquals(withoutYorr + 2, scn.GetPower(ship));
    }

    private void startBattleAgainstLukeAndWedge(VirtualTableScenario scn) {
        var fighter = scn.GetDSCard("black3");
        var red9 = scn.GetLSCard("red9");
        var red8 = scn.GetLSCard("red8");
        var dantooine = scn.GetDSCard("dantooine");

        scn.StartGame();
        scn.MoveLocationToTable(dantooine);
        scn.MoveCardsToLocation(dantooine, fighter, red9, red8);
        scn.BoardAsPilot(fighter, scn.GetDSCard("yorr"));
        scn.BoardAsPilot(red9, scn.GetLSCard("luke"));
        scn.BoardAsPilot(red8, scn.GetLSCard("wedge"));
        scn.AttachCardsTo(red9, scn.GetLSCard("laser"));
        scn.MoveCardsToLSHand(scn.GetLSCard("antilles"), scn.GetLSCard("pivot"));
        scn.LSActivateForceCheat(8);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(dantooine);
    }


    @Test
    public void CaptainYorrMayHaveYourStarshipHitInsteadOfExcludedFromBattle() {
        var scn = GetScenario();
        var yorr = scn.GetDSCard("yorr");
        var black3 = scn.GetDSCard("black3");
        var antilles = scn.GetLSCard("antilles");
        startBattleAgainstLukeAndWedge(scn);
        scn.LSPlayCard(antilles, "Exclude");
        scn.LSChooseCard(black3);
        scn.PassCardPlayResponses();
        scn.DSUseCardAction(yorr, "'Hit' Black 3 instead");
        scn.PassAllResponses();
        assertTrue(black3.isHit());
        assertTrue(scn.IsParticipatingInBattle(black3));
    }

    @Test
    public void CaptainYorrMayLetYourStarshipBeExcludedFromBattle() {
        var scn = GetScenario();
        var black3 = scn.GetDSCard("black3");
        var antilles = scn.GetLSCard("antilles");
        startBattleAgainstLukeAndWedge(scn);
        scn.LSPlayCard(antilles, "Exclude");
        scn.LSChooseCard(black3);
        scn.PassAllResponses();
        assertFalse(black3.isHit());
        assertFalse(scn.IsParticipatingInBattle(black3));
    }

    @Test
    public void CaptainYorrMayHaveYourStarshipHitInsteadOfMadeLostByOpponent() {
        var scn = GetScenario();
        var yorr = scn.GetDSCard("yorr");
        var black3 = scn.GetDSCard("black3");
        var pivot = scn.GetLSCard("pivot");
        var laser = scn.GetLSCard("laser");
        startBattleAgainstLukeAndWedge(scn);
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(laser, "Fire");
        scn.LSChooseCard(black3);
        scn.LSDecided(0);
        scn.PassForceUseResponses();
        scn.PassResponses("Fire ");
        scn.PassDestinyDrawResponses();
        scn.PassResponses("ABOUT_TO_BE_HIT");
        scn.DSPass();
        scn.LSPlayCard(pivot, "Make Black 3 lost");
        scn.LSChooseCard(black3);
        scn.PassCardPlayResponses();
        scn.DSUseCardAction(yorr, "'Hit' Black 3 instead");
        scn.PassAllResponses();
        assertTrue(black3.isHit());
        assertTrue(scn.IsParticipatingInBattle(black3));
    }
}
