package com.gempukku.swccgo.cards.set12.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Title;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertAtLocation;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** The Phantom Menace (AI) */
public class Card_12_140_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("quigon", "11_10"); // Qui-Gon Jinn
                    put("han", "1_11"); // Han Solo
                    put("obi", "1_21"); // Obi-Wan Kenobi
                }},
                new HashMap<>() {{
                    put("card", "12_140"); // The Phantom Menace
                    put("maul", "11_54"); // Darth Maul
                    put("nute", "12_112"); // Nute Gunray
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void ThePhantomMenaceAIStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("The Phantom Menace", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(7, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CORUSCANT);
            add(Icon.EPISODE_I);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.HOLOGRAM);
        }});
    }

    /** Is the card offered in the pending Dark Side choice from a card pile, and may it be chosen? */
    private boolean DSMayChoose(VirtualTableScenario scn, PhysicalCardImpl card) {
        var shown = scn.DSGetADParamAsList("blueprintId");
        var selectable = scn.DSGetADParamAsList("selectable");
        for (int i = 0; i < shown.size(); ++i) {
            if (shown.get(i).equals(card.getBlueprintId(true)) && selectable.get(i).equals("true"))
                return true;
        }
        return false;
    }

    @Test
    public void ThePhantomMenaceDeploysOnTableAndIsImmuneToAlter() {
        var scn = GetScenario();
        var menace = scn.GetDSCard("card");
        scn.StartGame();
        scn.MoveCardsToDSHand(menace);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(menace);
        scn.PassAllResponses();
        assertInZone(Zone.SIDE_OF_TABLE, menace);
        assertTrue(menace.getBlueprint().isImmuneToCardTitle(Title.Alter));
    }

    /** The Effect is on table, with Maul at Marketplace or not on table. */
    private VirtualTableScenario GetTableScenario(boolean withMaul) {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToDSSideOfTable(scn.GetDSCard("card"));
        if (withMaul)
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("maul"));
        return scn;
    }

    @Test
    public void ThePhantomMenaceDeploysANeimoidianFromReserveDeckOncePerTurn() {
        var scn = GetTableScenario(true);
        var menace = scn.GetDSCard("card");
        var nute = scn.GetDSCard("nute");
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.EnsureDSForcePile(8);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.MoveCardsToTopOfDSReserveDeck(nute, scn.GetDSCard("vader"));
        int force = scn.GetDSForcePileCount();
        scn.DSUseCardAction(menace);
        scn.PassAllResponses();
        assertTrue(DSMayChoose(scn, nute));
        assertFalse(DSMayChoose(scn, scn.GetDSCard("vader")));
        scn.DSChooseCard(nute);
        scn.PassAllResponses();
        scn.DSChooseCard(scn.GetDSStartingLocation());
        scn.PassAllResponses();
        assertAtLocation(scn.GetDSStartingLocation(), nute);
        assertEquals(force - 3, scn.GetDSForcePileCount());
        scn.LSPass();
        assertFalse(scn.DSCardActionAvailable(menace));
    }

    @Test
    public void ThePhantomMenaceNeedsMaulOnTableToDeployANeimoidian() {
        var scn = GetTableScenario(false);
        scn.SkipToDSTurn(Phase.DEPLOY);
        assertFalse(scn.DSCardActionAvailable(scn.GetDSCard("card")));
    }

    @Test
    public void ThePhantomMenaceMaulIsDefenseValuePlusTwoAndImmuneToAttritionWhilePresentWithOpponentsJedi() {
        var scn = GetTableScenario(true);
        var maul = scn.GetDSCard("maul");
        var modifiers = scn.game().getModifiersQuerying();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("han"));
        assertEquals(6, scn.GetDefense(maul));
        assertEquals(5, modifiers.getImmunityToAttritionLessThan(scn.gameState(), maul), VirtualTableScenario.epsilon);
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("quigon"));
        assertEquals(6 + 2, scn.GetDefense(maul));
        assertTrue(modifiers.getImmunityToAttritionLessThan(scn.gameState(), maul) > 100);
        scn.MoveCardsToLocation(scn.GetLSStartingLocation(), scn.GetLSCard("quigon"));
        assertEquals(6, scn.GetDefense(maul));
    }

    /** Qui-Gon, Han and Obi-Wan win a battle and your character is forfeited. */
    private Zone GetZoneAfterForfeiting(String character) {
        var scn = GetTableScenario(!character.equals("vader"));
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard(character), scn.GetLSCard("quigon"), scn.GetLSCard("han"), scn.GetLSCard("obi"));
        scn.SkipToDSTurn(Phase.BATTLE);
        scn.DSInitiateBattle(scn.GetDSStartingLocation());
        scn.SkipToDamageSegment(false);
        scn.DSPayBattleDamageFromCardInPlay(scn.GetDSCard(character));
        scn.PassAllResponses();
        assertInZone(Zone.LOST_PILE, scn.GetDSCard(character));
        return scn.GetDSCard("card").getZone();
    }

    @Test
    public void ThePhantomMenaceIsPlacedInUsedPileWhenMaulIsJustLost() {
        assertEquals(Zone.TOP_OF_USED_PILE, GetZoneAfterForfeiting("maul"));
        assertEquals(Zone.SIDE_OF_TABLE, GetZoneAfterForfeiting("vader"));
    }
}
