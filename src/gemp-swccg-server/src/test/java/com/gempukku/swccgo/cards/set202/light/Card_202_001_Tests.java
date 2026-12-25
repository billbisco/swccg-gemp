package com.gempukku.swccgo.cards.set202.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Species;
import com.gempukku.swccgo.common.TargetingReason;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Leia Organa (V) */
public class Card_202_001_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "202_1"); // Leia Organa
                    put("senate", "12_75"); // Coruscant: Galactic Senate
                    put("luke", "1_19"); // Luke Skywalker
                }},
                new HashMap<>() {{
                    put("trooper", "1_194"); // Stormtrooper
                    put("yularen", "1_166"); // Colonel Wullf Yularen
                    put("evazan", "1_172"); // Dr. Evazan
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void LeiaOrganaStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Leia Organa", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(3, card.getAbility(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(6, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.REBEL);
            add(Icon.WARRIOR);
            add(Icon.VIRTUAL_SET_2);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.LEADER);
            add(Keyword.SPY);
            add(Keyword.SENATOR);
            add(Keyword.FEMALE);
        }});
        assertEquals(Species.ALDERAANIAN, card.getSpecies());
    }

    @Test
    public void LeiaOrganaHasRebellionAgendaAndIsRepublicAtGalacticSenate() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("senate"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(0, scn.GetIconCount(scn.GetLSCard("card"), Icon.REPUBLIC));
        scn.MoveCardsToLocation(scn.GetLSCard("senate"), scn.GetLSCard("card"));
        assertEquals(1, scn.GetIconCount(scn.GetLSCard("card"), Icon.REPUBLIC));
        assertTrue(Filters.rebellion_agenda.accepts(scn.game(), scn.GetLSCard("card")));
    }

    @Test
    public void LeiaOrganaIsImmuneToAttritionLessThanThreeAndMayNotBeChoked() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        assertEquals(3, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetLSCard("card")), scn.epsilon);
        assertFalse(Filters.canBeTargetedBy(scn.GetDSCard("evazan"), TargetingReason.TO_BE_CHOKED).accepts(scn.game(), scn.GetLSCard("card")));
    }

    private VirtualTableScenario GetBattle(String dark) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetDSCard(dark));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertEquals(1, scn.GetLSBattleDestinyCount());
        return scn;
    }

    @Test
    public void LeiaOrganaMayAddDestinyToTotalPowerInsteadWithImperialLeader() {
        var scn = GetBattle("yularen");
        int power = scn.GetLSTotalPower();
        scn.PrepareLSDestiny(5);
        scn.LSUseCardAction(scn.GetLSCard("card"), "total power");
        scn.PassAllResponses();
        assertEquals(0, scn.GetLSBattleDestinyCount());
        scn.SkipToEndOfPowerSegment(false);
        scn.PassAllResponses();
        assertEquals(power + 5 - 1, scn.GetUnpaidDSBattleDamage());
    }

    @Test
    public void LeiaOrganaMayAddDestinyToAttritionWithImperialLeader() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("card"), scn.GetLSCard("luke"), scn.GetDSCard("yularen"), scn.GetDSCard("trooper"));
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.PrepareLSDestiny(5);
        scn.PrepareLSDestiny(3);
        scn.LSUseCardAction(scn.GetLSCard("card"), "attrition");
        scn.PassAllResponses();
        scn.SkipToEndOfPowerSegment(true);
        scn.PassAllResponses();
        assertEquals(3 + 5, scn.GetUnpaidDSAttrition());
    }

    @Test
    public void LeiaOrganaMayOnlyDrawBattleDestinyWithoutImperialLeader() {
        assertFalse(GetBattle("trooper").LSCardActionAvailable(GetBattle("trooper").GetLSCard("card")));
    }
}
