package com.gempukku.swccgo.cards.set1.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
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

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class Card_1_058_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("hour", "1_58");
                    put("trooper", "1_28");
                    put("leia", "5_7");
                    put("han", "1_11");
                    put("obiwan", "1_21");
                    put("alderaan", "1_121");
                    put("yoda", "4_2");
                    put("xwing", "1_143");
                }},
                new HashMap<>() {{
                    put("vader", "1_168");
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
    public void OurMostDesperateHourStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("hour").getBlueprint();

        assertEquals("Our Most Desperate Hour", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.PREMIERE, card.getExpansionSet());
        assertEquals(Rarity.R1, card.getRarity());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.UTINNI, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.UTINNI_EFFECT_THAT_RETRIEVES_FORCE);
        }});
    }

    @Test
    public void OurMostDesperateHourRetrievesOneForEachForceAttunedAndTwoForEachForceSensitiveOrJediWhenTargetReachesAlderaan() {
        var scn = GetScenario();
        var hour = scn.GetLSCard("hour");
        var trooper = scn.GetLSCard("trooper");
        var leia = scn.GetLSCard("leia");
        var han = scn.GetLSCard("han");
        var obiwan = scn.GetLSCard("obiwan");
        var alderaan = scn.GetLSCard("alderaan");
        var xwing = scn.GetLSCard("xwing");
        var tatooine = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(alderaan);
        scn.MoveCardsToLocation(tatooine, trooper);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), leia, han, obiwan);
        scn.MoveCardsToLSHand(hour);
        scn.MoveCardsToTopOfLSLostPile(scn.GetLSFillerRange(8));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(hour);
        scn.LSChooseCard(alderaan);
        assertTrue(scn.LSHasCardChoiceNotAvailable(leia));
        scn.LSChooseCard(trooper);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(alderaan, hour));
        int lost = scn.GetLSLostPileCount();
        assertEquals(8, lost);

        //test1: Han (ability 3) 1, Leia (4) 2, Obi-Wan (6) 2; Our Most Desperate Hour is then lost
        scn.MoveCardsToLocation(alderaan, xwing);
        scn.BoardAsPassenger(xwing, trooper);
        scn.SkipToPhase(Phase.BATTLE);
        scn.PassAllResponses();
        assertEquals(lost - 5 + 1, scn.GetLSLostPileCount()); //test1
        assertInZone(Zone.LOST_PILE, hour); //test1
    }
}
