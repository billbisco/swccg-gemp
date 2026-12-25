package com.gempukku.swccgo.cards.set14.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.ModelType;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_14_121_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("aat", "14_121");
                    put("pilot", "1_164");
                    put("droid", "14_80");
                    put("eisley", "1_295");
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
    public void ArmoredAttackTankStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("aat").getBlueprint();

        assertEquals("Armored Attack Tank", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_3, card.getUniqueness());
        assertEquals(ExpansionSet.THEED_PALACE, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getPower(), scn.epsilon);
        assertEquals(4, card.getArmor(), scn.epsilon);
        assertEquals(1, card.getLandspeed(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        assertEquals(CardSubtype.COMBAT, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.VEHICLE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.VEHICLE);
            add(Icon.EPISODE_I);
            add(Icon.THEED_PALACE);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.ENCLOSED);
        }});
        scn.BlueprintModelTypeCheck(card, new ArrayList<>() {{
            add(ModelType.AAT);
        }});
    }

    @Test
    public void ArmoredAttackTankAddsTwoBattleDestinyWhilePilotedAtSameSiteAsBattleDroid() {
        for (String mode : new String[]{"both", "pilot", "droid"}) {
            var scn = GetScenario();
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("aat"), scn.GetLSCard("luke"));
            if (!mode.equals("droid"))
                scn.BoardAsPilot(scn.GetDSCard("aat"), scn.GetDSCard("pilot"));
            if (!mode.equals("pilot"))
                scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("droid"));
            scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
            assertEquals(mode.equals("both") ? 2 : 0, scn.GetDSBattleDestinyCount());
        }
    }

    @Test
    public void ArmoredAttackTankIsImmuneToAttritionLessThanFour() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("aat"));
        scn.BoardAsPilot(scn.GetDSCard("aat"), scn.GetDSCard("pilot"));
        assertEquals(4, scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), scn.GetDSCard("aat")), scn.epsilon);
        assertEquals(3, scn.GetPassengerCapacity(scn.GetDSCard("aat")));
    }
}
