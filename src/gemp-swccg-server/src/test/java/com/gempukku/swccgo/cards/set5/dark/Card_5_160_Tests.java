package com.gempukku.swccgo.cards.set5.dark;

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
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class Card_5_160_Tests {
    protected VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19");
                    put("rifle", "1_153");
                }},
                new HashMap<>() {{
                    put("levitation", "5_160");
                    put("vader", "1_168");
                    put("tarkin", "1_179");
                    put("blaster", "1_312");
                    put("comlink", "1_201");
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
    public void WeaponLevitationStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("levitation").getBlueprint();

        assertEquals("Weapon Levitation", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(ExpansionSet.CLOUD_CITY, card.getExpansionSet());
        assertEquals(Rarity.U, card.getRarity());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.CLOUD_CITY);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    private boolean DSOffered(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.DSAnyDecisionsAvailable() && scn.DSCardActionAvailable(card);
    }

    @Test
    public void WeaponLevitationTakesWeaponIntoHandFromUsedPile() {
        var scn = GetScenario();
        var levitation = scn.GetDSCard("levitation");
        var blaster = scn.GetDSCard("blaster");
        var comlink = scn.GetDSCard("comlink");

        scn.StartGame();
        scn.MoveCardsToDSHand(levitation);
        scn.SkipToDSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfDSUsedPile(blaster, comlink);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSPlayUsedInterrupt(levitation);
        scn.PassAllResponses();
        assertEquals(1, scn.DSGetSelectableCount());
        scn.DSChooseCard(blaster);
        scn.PassAllResponses();
        assertInHand(blaster);
        assertInZone(Zone.USED_PILE, levitation);
    }

    @Test
    public void WeaponLevitationStealsCharacterWeaponWithAbilityMoreThanThreeWhenBattleIsInitiated() {
        var scn = GetScenario();
        var levitation = scn.GetDSCard("levitation");
        var vader = scn.GetDSCard("vader");
        var tarkin = scn.GetDSCard("tarkin");
        var luke = scn.GetLSCard("luke");
        var rifle = scn.GetLSCard("rifle");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, vader, tarkin, luke);
        scn.AttachCardsTo(luke, rifle);
        scn.MoveCardsToDSHand(levitation);
        scn.LSActivateForceCheat(1);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        scn.DSPlayLostInterrupt(levitation);
        scn.DSChooseCard(rifle);
        assertTrue(scn.DSHasCardChoiceNotAvailable(tarkin));
        scn.DSChooseCard(vader);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(vader, rifle));
        assertEquals(VirtualTableScenario.DS, rifle.getOwner());
        assertInZone(Zone.LOST_PILE, levitation);
    }

    @Test
    public void WeaponLevitationStealsNothingWithoutAbilityMoreThanThree() {
        var scn = GetScenario();
        var levitation = scn.GetDSCard("levitation");
        var tarkin = scn.GetDSCard("tarkin");
        var luke = scn.GetLSCard("luke");
        var rifle = scn.GetLSCard("rifle");
        var site = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(site, tarkin, luke);
        scn.AttachCardsTo(luke, rifle);
        scn.MoveCardsToDSHand(levitation);
        scn.LSActivateForceCheat(1);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSInitiateBattle(site);
        assertFalse(DSOffered(scn, levitation));
    }
}
