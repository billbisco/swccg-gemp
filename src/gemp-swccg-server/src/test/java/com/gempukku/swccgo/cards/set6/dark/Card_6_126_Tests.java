package com.gempukku.swccgo.cards.set6.dark;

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

public class Card_6_126_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("wookiee", "7_50");
                    put("rebel", "1_28");
                    put("rebel2", "8_23");
                }},
                new HashMap<>() {{
                    put("trandoshan", "6_126");
                    put("bossk", "4_92");
                    put("vader", "1_168");
                    put("chamber", "6_162");
                    put("bounty", "5_113");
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
    public void TrandoshanStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("trandoshan").getBlueprint();

        assertEquals("Trandoshan", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNRESTRICTED, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(Rarity.C, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(3, card.getPower(), scn.epsilon);
        assertEquals(1, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(2, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.ALIEN);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.ALIEN);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void TrandoshanIsPowerAndForfeitPlusOneAtSameSiteAsAWookieeOrWhileBosskAtAudienceChamber() {
        var scn = GetScenario();
        var wookiee = scn.GetLSCard("wookiee");
        var trandoshan = scn.GetDSCard("trandoshan");
        var bossk = scn.GetDSCard("bossk");
        var chamber = scn.GetDSCard("chamber");
        var lsSite = scn.GetLSStartingLocation();
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(dsSite, trandoshan, bossk);
        assertEquals(3, scn.GetPower(trandoshan));
        assertEquals(2, scn.GetForfeit(trandoshan));
        scn.MoveCardsToLocation(chamber, bossk);
        assertEquals(4, scn.GetPower(trandoshan));
        assertEquals(3, scn.GetForfeit(trandoshan));
        scn.MoveCardsToLocation(dsSite, wookiee);
        assertEquals(4, scn.GetPower(trandoshan));
        scn.MoveCardsToLocation(lsSite, bossk);
        assertEquals(4, scn.GetPower(trandoshan));
        assertEquals(3, scn.GetForfeit(trandoshan));
        scn.MoveCardsToLocation(lsSite, wookiee);
        assertEquals(3, scn.GetPower(trandoshan));
    }

    private int AttritionAgainstLightSide(String bountyOn) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetDSCard("trandoshan"), scn.GetDSCard("vader"), scn.GetLSCard("rebel"), scn.GetLSCard("rebel2"));
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("wookiee"));
        scn.AttachCardsTo(scn.GetLSCard(bountyOn), scn.GetDSCard("bounty"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.PrepareDSDestiny(4);
        scn.DSStartBattleAndSkipToWeaponsSegment(site);
        scn.SkipToPowerSegment();
        scn.SkipBattleDestinyDraws(true);
        scn.PassAllResponses();
        return scn.GetUnpaidLSAttrition();
    }

    @Test
    public void TrandoshanAddsOneToAttritionInBattleAtSameSiteAsABounty() {
        assertEquals(AttritionAgainstLightSide("wookiee") + 1, AttritionAgainstLightSide("rebel"));
    }
}
