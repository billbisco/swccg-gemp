package com.gempukku.swccgo.cards.set3.light;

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

public class Card_3_010_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("rieekan", "3_10");
                    put("trooper", "1_28");
                    put("wuher", "1_12");
                    put("corridor", "3_58");
                    put("perimeter", "3_56");
                }},
                new HashMap<>() {{
                    put("squadron", "3_100");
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
    public void GeneralCarlistRieekanStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("rieekan").getBlueprint();

        assertEquals("General Carlist Rieekan", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.HOTH, card.getExpansionSet());
        assertEquals(Rarity.R2, card.getRarity());
        assertEquals(1, card.getDestiny(), scn.epsilon);
        assertEquals(2, card.getPower(), scn.epsilon);
        assertEquals(2, card.getAbility(), scn.epsilon);
        assertEquals(3, card.getDeployCost(), scn.epsilon);
        assertEquals(5, card.getForfeit(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.REBEL);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.HOTH);
            add(Icon.REBEL);
            add(Icon.WARRIOR);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.GENERAL);
            add(Keyword.LEADER);
        }});
    }

    @Test
    public void GeneralCarlistRieekanAddsOneToPowerOfRebelsPresentWithHimAtHothSite() {
        var scn = GetScenario();
        var rieekan = scn.GetLSCard("rieekan");
        var trooper = scn.GetLSCard("trooper");
        var wuher = scn.GetLSCard("wuher");
        var perimeter = scn.GetLSCard("perimeter");
        var other = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveLocationToTable(perimeter);
        scn.MoveCardsToLocation(other, rieekan, trooper);
        assertEquals(1, scn.GetPower(trooper));
        scn.MoveCardsToLocation(perimeter, rieekan, trooper, wuher);
        assertEquals(2, scn.GetPower(trooper));
        assertEquals(1, scn.GetPower(wuher));
        assertEquals(2, scn.GetPower(rieekan));
    }

    @Test
    public void GeneralCarlistRieekanCancelsDeathSquadronForOneForce() {
        var scn = GetScenario();
        var rieekan = scn.GetLSCard("rieekan");
        var perimeter = scn.GetLSCard("perimeter");
        var squadron = scn.GetDSCard("squadron");

        scn.StartGame();
        scn.MoveLocationToTable(perimeter);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), rieekan);
        scn.AttachCardsTo(perimeter, squadron);
        scn.SkipToLSTurn(Phase.CONTROL);
        int force = scn.GetLSForcePileCount();
        scn.LSUseCardAction(rieekan, "Death Squadron");
        scn.LSChooseCard(squadron);
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, squadron);
        assertEquals(force - 1, scn.GetLSForcePileCount());
    }
}
