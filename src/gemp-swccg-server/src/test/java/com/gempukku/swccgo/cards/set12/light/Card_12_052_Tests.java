package com.gempukku.swccgo.cards.set12.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

public class Card_12_052_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("guts", "12_52");
                    put("han", "1_11");
                    put("luke", "1_19");
                    put("rebel", "1_28");
                    put("audience", "6_81");
                }},
                new HashMap<>() {{
                    put("scum", "6_149");
                    put("alien", "1_184");
                    put("alter", "1_234");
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
    public void YouveGotALotOfGutsComingHereStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("guts").getBlueprint();

        assertEquals("You've Got A Lot Of Guts Coming Here", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CORUSCANT, card.getExpansionSet());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void YouveGotALotOfGutsComingHereUniqueRebelsOfAbilityThreeArePowerAndForfeitPlusOneOrPlusTwo() {
        var scn = GetScenario();
        //test1: +1 at another site
        //test2: +2 at a Cloud City site and at a Jabba's Palace site
        //test3: not ability 4, not ability 1
        var guts = scn.GetLSCard("guts");
        var han = scn.GetLSCard("han");
        var luke = scn.GetLSCard("luke");
        var rebel = scn.GetLSCard("rebel");
        var audience = scn.GetLSCard("audience");
        var market = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(audience);
        scn.MoveCardsToLocation(market, han, luke, rebel);
        int power = scn.GetPower(han);
        int forfeit = scn.GetForfeit(han);
        int lukePower = scn.GetPower(luke);
        int rebelPower = scn.GetPower(rebel);
        scn.MoveCardsToLSSideOfTable(guts);
        assertEquals(power + 1, scn.GetPower(han)); //test1
        assertEquals(forfeit + 1, scn.GetForfeit(han)); //test1
        assertEquals(lukePower, scn.GetPower(luke)); //test3
        assertEquals(rebelPower, scn.GetPower(rebel)); //test3
        for (var site : new PhysicalCardImpl[] {scn.GetLSStartingLocation(), audience}) {
            scn.MoveCardsToLocation(site, han);
            assertEquals(power + 2, scn.GetPower(han)); //test2
            assertEquals(forfeit + 2, scn.GetForfeit(han)); //test2
        }
    }

    /** Dark Side initiates a battle with Scum And Villainy on table; how much Force does it retrieve? */
    private int Retrieved(VirtualTableScenario scn, boolean hanAtBattleground) {
        var guts = scn.GetLSCard("guts");
        var han = scn.GetLSCard("han");
        var rebel = scn.GetLSCard("rebel");
        var audience = scn.GetLSCard("audience");
        var scum = scn.GetDSCard("scum");
        var alien = scn.GetDSCard("alien");
        var market = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveLocationToTable(audience);
        scn.AttachCardsTo(audience, scum);
        scn.MoveCardsToLSSideOfTable(guts);
        scn.MoveCardsToLocation(market, alien, rebel);
        if (hanAtBattleground)
            scn.MoveCardsToLocation(scn.GetLSStartingLocation(), han);
        scn.MoveCardsToTopOfDSLostPile(scn.GetDSFiller(1), scn.GetDSFiller(2), scn.GetDSFiller(3));
        scn.SkipToPhase(Phase.BATTLE);
        int lost = scn.GetDSLostPileCount();
        scn.DSInitiateBattle(market);
        scn.PassAllResponses();
        return lost - scn.GetDSLostPileCount();
    }

    @Test
    public void YouveGotALotOfGutsComingHereOpponentRetrievesNoForceFromScumAndVillainyWhileHanAtBattleground() {
        var scn = GetScenario();
        assertEquals(2, Retrieved(scn, false));
        assertEquals(0, Retrieved(GetScenario(), true));
    }

    @Test
    public void YouveGotALotOfGutsComingHereIsImmuneToAlter() {
        var scn = GetScenario();
        var guts = scn.GetLSCard("guts");
        var alter = scn.GetDSCard("alter");
        var vader = scn.GetDSCard("vader");
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(guts);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), vader);
        scn.MoveCardsToDSHand(alter);
        scn.SkipToPhase(Phase.CONTROL);
        assertFalse(scn.DSCardPlayAvailable(alter));
    }
}
