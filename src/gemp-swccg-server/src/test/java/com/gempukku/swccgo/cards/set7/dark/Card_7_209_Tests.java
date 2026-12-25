package com.gempukku.swccgo.cards.set7.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Rarity;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;

public class Card_7_209_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                }},
                new HashMap<>() {{
                    put("umpass", "7_209");
                    put("greeata", "7_179");
                    put("bossk", "4_92");
                    put("chamber", "6_162");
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
    public void UmpassStayStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("umpass").getBlueprint();

        assertEquals("Umpass-stay", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.SPECIAL_EDITION, card.getExpansionSet());
        assertEquals(Rarity.R, card.getRarity());
        assertEquals(2, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(4, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.SPECIAL_EDITION);
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.MUSICIAN);
            add(Keyword.SPY);
        }});
    }

    @Test
    public void UmpassStayIsPowerPlusTwoAtJabbasPalaceSiteAndHelpsYourOtherMusiciansAtSameSite() {
        var scn = GetScenario();
        var umpass = scn.GetDSCard("umpass");
        var greeata = scn.GetDSCard("greeata");
        var bossk = scn.GetDSCard("bossk");
        var chamber = scn.GetDSCard("chamber");
        var mq = scn.game().getModifiersQuerying();
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(site, umpass, bossk);
        scn.MoveCardsToLocation(chamber, greeata);
        assertEquals(3, scn.GetPower(umpass));
        assertEquals(2, scn.GetPower(greeata));
        assertEquals(4, mq.getImmunityToAttritionLessThan(scn.gameState(), umpass), scn.epsilon);

        scn.MoveCardsToLocation(chamber, umpass, bossk);
        assertEquals(5, scn.GetPower(umpass));
        assertEquals(4, scn.GetPower(greeata));
        assertEquals(3, mq.getImmunityToAttritionLessThan(scn.gameState(), greeata), scn.epsilon);
        assertEquals(4, scn.GetPower(bossk));
    }
}
