package com.gempukku.swccgo.cards.set601.dark;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import com.gempukku.swccgo.game.PhysicalCardImpl;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Trophy Of A Kill */
public class Card_601_155_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("disarmed", "1_48"); // Disarmed
                    put("luke", "1_19"); // Luke Skywalker
                    put("blaster", "1_152"); // Blaster
                }},
                new HashMap<>() {{
                    put("card", "601_155"); // Trophy Of A Kill
                    put("mara", "110_10"); // Mara Jade, The Emperor's Hand
                    put("grievous", "203_27"); // General Grievous
                    put("trooper", "1_194"); // Stormtrooper
                    put("saber", "110_11"); // Mara Jade's Lightsaber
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
    public void TrophyOfAKillStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Trophy Of A Kill", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_2, card.getUniqueness());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.DEVICE);
            add(Icon.PREMIUM);
            add(Icon.LEGACY_BLOCK_7);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    @Test
    public void TrophyOfAKillDeploysOnGrievousOrYourFemaleOfAbilityAboveThree() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var mara = scn.GetDSCard("mara");
        var grievous = scn.GetDSCard("grievous");
        var trooper = scn.GetDSCard("trooper");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, mara, grievous, trooper);
        scn.MoveCardsToDSHand(card);
        scn.SkipToPhase(Phase.DEPLOY);
        scn.DSDeployCard(card);
        assertTrue(scn.DSHasCardChoicesAvailable(mara, grievous));
        assertTrue(scn.DSHasCardChoiceNotAvailable(trooper));
        scn.DSChooseCard(mara);
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(mara, card));
    }

    @Test
    public void TrophyOfAKillAddsTwoToImmunityAndToPowerOfFemale() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var mara = scn.GetDSCard("mara");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, mara);
        int power = scn.GetPower(mara);
        float immunity = Immunity(scn, mara);
        scn.AttachCardsTo(mara, card);
        assertEquals(power + 2, scn.GetPower(mara));
        assertEquals(immunity + 2, Immunity(scn, mara), scn.epsilon);
    }

    @Test
    public void TrophyOfAKillAddsTwoToImmunityButNoPowerOfGrievous() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var grievous = scn.GetDSCard("grievous");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, grievous);
        int power = scn.GetPower(grievous);
        scn.AttachCardsTo(grievous, card);
        assertEquals(power, scn.GetPower(grievous));
        assertEquals(4 + 2, Immunity(scn, grievous), scn.epsilon);
    }

    @Test
    public void TrophyOfAKillMayAddOneToForceDrainWherePresent() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var mara = scn.GetDSCard("mara");
        var lsSite = scn.GetLSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, mara);
        scn.AttachCardsTo(mara, card);
        scn.SkipToPhase(Phase.CONTROL);
        scn.DSForceDrainAt(lsSite);
        scn.LSPass();
        scn.DSUseCardAction(card, "Add 1 to Force drain");
        scn.PassAllResponses();
        assertEquals(scn.GetLSIconsOnLocation(lsSite) + 1, scn.GetForceDrainTotal());
    }

    @Test
    public void TrophyOfAKillIsLostWhenCharacterIsDisarmed() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var disarmed = scn.GetLSCard("disarmed");
        var luke = scn.GetLSCard("luke");
        var blaster = scn.GetLSCard("blaster");
        var mara = scn.GetDSCard("mara");
        var saber = scn.GetDSCard("saber");
        var dsSite = scn.GetDSStartingLocation();

        scn.StartGame();
        scn.MoveCardsToLocation(dsSite, mara, luke);
        scn.AttachCardsTo(mara, card, saber);
        scn.AttachCardsTo(luke, blaster);
        scn.MoveCardsToLSHand(disarmed);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSDeployCard(disarmed);
        scn.LSChooseCard(mara);
        scn.PassAllResponses();
        assertInZone(Zone.TOP_OF_LOST_PILE, card);
    }

    private float Immunity(VirtualTableScenario scn, PhysicalCardImpl character) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), character);
    }
}
