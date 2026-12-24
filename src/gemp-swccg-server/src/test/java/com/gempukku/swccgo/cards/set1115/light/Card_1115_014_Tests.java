package com.gempukku.swccgo.cards.set1115.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Rarity;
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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_1115_014_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("insurrection", "1115_14");
                    put("nod", "4_28");
                    put("talon", "1240_75");
                    put("boshek", "1_4");
                    put("blockFour", "1240_87");
                    put("yavin", "1_135");
                    put("cantina", "1_128");
                    put("dutch", "1_8");
                }},
                new HashMap<>() {{
                    put("trooper", "1_194");
                    put("vader", "1_168");
                }},
                10, 10,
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
    public void InsurrectionStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("insurrection").getBlueprint();

        assertEquals("Insurrection", card.getTitle());
        assertTrue(card.hasVirtualSuffix());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.NORMAL, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.EFFECT);
        }});
        assertEquals(ExpansionSet.VIRTUAL_ORIGINAL_SET_15, card.getExpansionSet());
        assertEquals(Rarity.V, card.getRarity());
        assertTrue(card.isImmuneToCardTitle(Title.Alter));
    }

    @Test
    public void InsurrectionDeploysNoDisintegrationsFromReserveDeckOncePerTurn() {
        var scn = GetScenario();
        var insurrection = scn.GetLSCard("insurrection");
        var nod = scn.GetLSCard("nod");

        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(insurrection);
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.EnsureForcePile(scn.LS, 8);
        scn.MoveCardsToTopOfLSReserveDeck(nod);

        assertTrue(scn.LSCardActionAvailable(insurrection, "Deploy No Disintegrations!"));
        scn.LSUseCardAction(insurrection, "Deploy No Disintegrations!");
        scn.PassAllResponses();
        scn.LSChooseCard(nod);
        scn.PassAllResponses();
        assertEquals(Zone.SIDE_OF_TABLE, nod.getZone());

        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(insurrection, "Deploy No Disintegrations!"));
    }

    @Test
    public void InsurrectionAbility3CharacterUsesDefenseValueOfOtherCharacterPresentWhenTargetedByWeapons() {
        var scn = GetScenario();
        var insurrection = scn.GetLSCard("insurrection");
        var talon = scn.GetLSCard("talon");
        var boshek = scn.GetLSCard("boshek");
        var trooper = scn.GetDSCard("trooper");
        var site = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, talon, boshek, trooper);
        scn.MoveCardsToLSSideOfTable(insurrection);
        var mq = scn.game().getModifiersQuerying();
        assertEquals(3, mq.getDefenseValue(scn.gameState(), talon), scn.epsilon);

        // Targeted by a weapon: uses BoShek's defense value (ability 4).
        scn.gameState().beginWeaponFiring(trooper, null);
        scn.gameState().getWeaponFiringState().setTarget(talon);
        assertEquals(4, mq.getDefenseValue(scn.gameState(), talon), scn.epsilon);
        // BoShek (ability 4) is not affected.
        assertEquals(4, mq.getDefenseValue(scn.gameState(), boshek), scn.epsilon);
        scn.gameState().finishWeaponFiring();

        // Not targeted: back to its own defense value.
        assertEquals(3, mq.getDefenseValue(scn.gameState(), talon), scn.epsilon);
    }

    @Test
    public void InsurrectionNoDefenseValueChangeWithoutOtherCharacterPresent() {
        var scn = GetScenario();
        var insurrection = scn.GetLSCard("insurrection");
        var talon = scn.GetLSCard("talon");
        var boshek = scn.GetLSCard("boshek");
        var trooper = scn.GetDSCard("trooper");
        var site = scn.GetLSStartingLocation();
        var other = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, talon, trooper);
        scn.MoveCardsToLocation(other, boshek);
        scn.MoveCardsToLSSideOfTable(insurrection);
        scn.gameState().beginWeaponFiring(trooper, null);
        scn.gameState().getWeaponFiringState().setTarget(talon);
        assertEquals(3, scn.game().getModifiersQuerying().getDefenseValue(scn.gameState(), talon), scn.epsilon);
        scn.gameState().finishWeaponFiring();
    }

    /** Hidden Base (V) [Virtual Set 15] on its front side, with one battleground system and one unique battleground site on top of Reserve Deck. */
    private VirtualTableScenario hiddenBaseGame(String insurrectionId) {
        var scn = GetScenario();
        scn.StartGame();
        // Created after setup so that it is not chosen as the starting objective.
        var objective = (PhysicalCardImpl) scn.gameState().createPhysicalCard(scn.LS, VirtualTableScenario._cardLibrary, "1115_12");
        scn.gameState().addCardToZone(objective, Zone.SIDE_OF_TABLE, scn.LS, true, false, false);
        objective.setObjectiveDeploymentComplete(true);
        if (insurrectionId != null) {
            scn.MoveCardsToLSSideOfTable(scn.GetLSCard(insurrectionId));
        }
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.MoveCardsToTopOfLSReserveDeck(scn.GetLSCard("yavin"), scn.GetLSCard("cantina"));
        scn.LSUseCardAction(objective, "Deploy battleground system from Reserve Deck");
        scn.PassAllResponses();
        return scn;
    }

    private boolean selectable(VirtualTableScenario scn, String card) {
        int index = scn.LSGetADParamAsList("blueprintId").indexOf(scn.GetLSCard(card).getBlueprintId(true));
        assertTrue(index >= 0);
        return Boolean.parseBoolean(scn.LSGetADParam("selectable")[index]);
    }

    @Test
    public void InsurrectionTreatsBattlegroundSystemOnSetFifteenObjectiveAsUniqueBattlegroundSite() {
        //test1: without Insurrection, Hidden Base (V) deploys a battleground system
        //test2: with it, the objective deploys a unique battleground site instead
        //test3: the Virtual Block 4 printing of Insurrection does not change a [Virtual Set 15] objective
        var without = hiddenBaseGame(null);
        assertTrue(selectable(without, "yavin")); //test1
        assertFalse(selectable(without, "cantina")); //test1
        var with = hiddenBaseGame("insurrection");
        assertFalse(selectable(with, "yavin")); //test2
        assertTrue(selectable(with, "cantina")); //test2
        var blockFour = hiddenBaseGame("blockFour");
        assertTrue(selectable(blockFour, "yavin")); //test3
        assertFalse(selectable(blockFour, "cantina")); //test3
    }

    @Test
    public void InsurrectionUsesOnlyYourOwnHigherDefenseValueAndOnlyForAbilityThree() {
        var scn = GetScenario();
        var talon = scn.GetLSCard("talon");
        var dutch = scn.GetLSCard("dutch");
        var boshek = scn.GetLSCard("boshek");
        var vader = scn.GetDSCard("vader");
        var site = scn.GetLSStartingLocation();
        var mq = scn.game().getModifiersQuerying();
        scn.StartGame();
        scn.MoveCardsToLSSideOfTable(scn.GetLSCard("insurrection"));
        // Dutch (ability 2) and the opponent's Darth Vader (ability 6) are present with Talon Karrde
        scn.MoveCardsToLocation(site, talon, dutch, vader);
        scn.gameState().beginWeaponFiring(vader, null);
        scn.gameState().getWeaponFiringState().setTarget(talon);
        assertEquals(3, mq.getDefenseValue(scn.gameState(), talon), scn.epsilon);
        scn.gameState().finishWeaponFiring();
        // ability 2 may not use BoShek's defense value
        scn.MoveCardsToLocation(site, boshek);
        scn.gameState().beginWeaponFiring(vader, null);
        scn.gameState().getWeaponFiringState().setTarget(dutch);
        assertEquals(2, mq.getDefenseValue(scn.gameState(), dutch), scn.epsilon);
        scn.gameState().finishWeaponFiring();
    }
}
