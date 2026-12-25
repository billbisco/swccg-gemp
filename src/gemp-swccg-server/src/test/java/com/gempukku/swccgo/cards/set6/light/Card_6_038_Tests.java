package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.TargetId;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.filters.Filters;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_6_038_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("doallyn", "6_38");
                    put("mask", "1_67");
                    put("luke", "1_19");
                    put("wolfman", "1_30");
                }},
                new HashMap<>() {{
                    put("alter", "1_234");
                    put("vader", "1_168");
                    put("stormtrooper", "1_194");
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
    public void SergeantDoallynStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("doallyn").getBlueprint();

        assertEquals("Sergeant Doallyn", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(4, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GAMBLER);
            add(Keyword.MERCENARY);
        }});
    }

    private float Forfeit(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getForfeit(scn.gameState(), card);
    }

    @Test
    public void SergeantDoallynMakesTuskenBreathMaskNonuniqueAndImmuneToAlterWhileOnTatooine() {
        var scn = GetScenario();
        var doallyn = scn.GetLSCard("doallyn");
        var mask = scn.GetLSCard("mask");
        var luke = scn.GetLSCard("luke");
        var alter = scn.GetDSCard("alter");
        var vader = scn.GetDSCard("vader");

        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), doallyn, luke);
        scn.AttachCardsTo(scn.GetDSStartingLocation(), mask);
        mask.setTargetedCard(TargetId.UTINNI_EFFECT_TARGET_1, null, luke, Filters.sameCardId(luke));
        scn.MoveCardsToDSHand(alter);
        //test1: Doallyn is on Cloud City
        scn.SkipToDSTurn(Phase.CONTROL);
        assertTrue(Filters.unique.accepts(scn.game(), mask)); //test1
        assertTrue(scn.DSCardPlayAvailable(alter)); //test1

        //test2: he is on Tatooine
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), doallyn);
        scn.SkipToPhase(Phase.DEPLOY);
        assertFalse(Filters.unique.accepts(scn.game(), mask)); //test2
        assertFalse(scn.DSCardPlayAvailable(alter)); //test2
    }

    @Test
    public void SergeantDoallynLetsTuskenBreathMaskTargetCharacterOnTatooineAndDoublesItsBonuses() {
        var scn = GetScenario();
        var doallyn = scn.GetLSCard("doallyn");
        var mask = scn.GetLSCard("mask");
        var luke = scn.GetLSCard("luke");
        var wolfman = scn.GetLSCard("wolfman");
        var stormtrooper = scn.GetDSCard("stormtrooper");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, doallyn, luke, wolfman, stormtrooper);
        scn.MoveCardsToLSHand(mask);
        scn.LSActivateForceCheat(3);
        scn.StartBattleAndSkipToWeaponsSegment(site);
        scn.SkipToDamageSegment(false);
        scn.LSDeployCard(mask);
        scn.LSChooseCard(site);
        scn.LSChooseCard(luke);
        scn.PassAllResponses();
        assertEquals(3 + 4, scn.GetPower(luke));
        assertEquals(7 + 4, Forfeit(scn, luke), scn.epsilon);
    }
}
