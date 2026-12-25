package com.gempukku.swccgo.cards.set6.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_6_067_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("sabacc", "6_67");
                    put("han", "1_11");
                    put("luke", "1_19");
                    put("jawa", "1_12");
                    put("lando", "5_5");
                    put("desert", "6_85");
                    put("entrance", "6_86");
                    put("ls_blaster", "1_152");
                }},
                new HashMap<>() {{
                    put("chamber", "6_162");
                    put("klaatu", "6_112");
                    put("blaster", "1_311");
                    put("stormtrooper", "1_194");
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
    public void JabbasPalaceSabaccStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("sabacc").getBlueprint();

        assertEquals("Jabba's Palace Sabacc", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.JABBAS_PALACE, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(3, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.JABBAS_PALACE);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private void playSabacc(VirtualTableScenario scn, PhysicalCardImpl light1, PhysicalCardImpl light2, PhysicalCardImpl dark1, PhysicalCardImpl dark2) {
        var sabacc = scn.GetLSCard("sabacc");
        var han = scn.GetLSCard("han");
        var luke = scn.GetLSCard("luke");
        var chamber = scn.GetDSCard("chamber");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, han, luke);
        scn.MoveCardsToLSHand(sabacc);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfLSReserveDeck(light1, light2);
        scn.MoveCardsToTopOfDSReserveDeck(dark1, dark2);
        scn.LSPlayCard(sabacc);
        assertTrue(scn.LSHasCardChoiceNotAvailable(luke));
        scn.LSChooseCard(han);
        scn.PassAllResponsesUntil("Do you want to draw another sabacc card?");
        scn.DSChooseNo();
        scn.LSChooseNo();
    }

    @Test
    public void JabbasPalaceSabaccTreatsDesertAsWildCardOfOneToSix() {
        var scn = GetScenario();
        var desert = scn.GetLSCard("desert");

        playSabacc(scn, desert, scn.GetLSDestiny(5), scn.GetDSDestiny(3), scn.GetDSDestiny(4));
        scn.LSChooseCard(desert);
        scn.LSExpectDecision("Choose wild card value");
        assertEquals("1", scn.LSGetFirstADParam("min"));
        assertEquals("6", scn.LSGetFirstADParam("max"));
        scn.LSDecided(6);
        assertEquals(5 + 6, scn.GetLSSabaccTotal());
    }

    @Test
    public void JabbasPalaceSabaccLetsGamblerUseAlienAsFour() {
        var scn = GetScenario();
        var jawa = scn.GetLSCard("jawa");

        playSabacc(scn, jawa, scn.GetLSDestiny(5), scn.GetDSDestiny(3), scn.GetDSDestiny(4));
        scn.LSChooseCard(jawa);
        scn.LSExpectDecision("4 as the clone card value");
        scn.LSChooseYes();
        assertEquals(5 + 4, scn.GetLSSabaccTotal());
    }

    @Test
    public void JabbasPalaceSabaccRequiresCharacterAtAJabbasPalaceSite() {
        var scn = GetScenario();
        var sabacc = scn.GetLSCard("sabacc");
        var han = scn.GetLSCard("han");
        var luke = scn.GetLSCard("luke");
        var chamber = scn.GetDSCard("chamber");

        scn.StartGame();
        scn.MoveLocationToTable(chamber);
        scn.MoveCardsToLocation(chamber, luke);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), han);
        scn.MoveCardsToLSHand(sabacc);
        scn.SkipToLSTurn(Phase.CONTROL);
        assertFalse(scn.LSCardPlayAvailable(sabacc));
    }
}
