package com.gempukku.swccgo.cards.set2273.dark;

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

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.cards.Vb89VersionAsserts.*;
import static com.gempukku.swccgo.cards.set2271.VersionAsserts.assertVersion;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Original Trophy Of A Kill (Jun 2011 slip: "Deploy on Cyborg Commander, Galen, or ..."), a version of 1273_11. */
public class Card_2273_011_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("disarmed", "1_48");
                    put("luke", "1_19");
                    put("blaster", "1_152");
                }},
                new HashMap<>() {{
                    put("trophy", "2273_11");
                    put("galen", "601_81");
                    put("mara", "110_10");
                    put("juno", "2240_3"); // female of ability 3
                    put("vader", "1_168");
                    put("saber", "1_314"); // Dark Jedi Lightsaber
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
    public void TrophyOfAKillStatsIconsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("trophy").getBlueprint();

        assertEquals("Trophy Of A Kill", card.getTitle());
        assertFalse(card.hasVirtualSuffix());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(Uniqueness.RESTRICTED_2, card.getUniqueness());
        assertEquals(6, card.getDestiny(), scn.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.DEVICE);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PREMIUM);
            add(Icon.DEVICE);
            add(Icon.LEGACY_BLOCK_7);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_CHARACTERS);
        }});
    }

    @Test
    public void TrophyOfAKillDeploysOnGalenOrYourFemaleOfAbilityMoreThanThree() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("galen"), scn.GetDSCard("mara"), scn.GetDSCard("juno"), scn.GetDSCard("vader"));
        scn.MoveCardsToDSHand(scn.GetDSCard("trophy"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.DSDeployCard(scn.GetDSCard("trophy"));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("galen")));
        assertTrue(scn.DSHasCardChoiceAvailable(scn.GetDSCard("mara")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("juno")));
        assertFalse(scn.DSHasCardChoiceAvailable(scn.GetDSCard("vader")));
    }

    private float Immunity(VirtualTableScenario scn, PhysicalCardImpl card) {
        return scn.game().getModifiersQuerying().getImmunityToAttritionLessThan(scn.gameState(), card);
    }

    @Test
    public void TrophyOfAKillAddsTwoToImmunityAndToPowerOnlyIfFemale() {
        for (String character : new String[]{"galen", "mara"}) {
            var scn = GetScenario();
            var card = scn.GetDSCard(character);
            scn.StartGame();
            scn.MoveCardsToLocation(scn.GetDSStartingLocation(), card);
            int power = scn.GetPower(card);
            float immunity = Immunity(scn, card);
            scn.AttachCardsTo(card, scn.GetDSCard("trophy"));
            assertEquals(power + (character.equals("mara") ? 2 : 0), scn.GetPower(card));
            assertEquals(immunity > 0 ? immunity + 2 : 0, Immunity(scn, card), scn.epsilon);
        }
    }

    @Test
    public void TrophyOfAKillMayAddOneToForceDrainWherePresent() {
        for (boolean add : new boolean[]{true, false}) {
            var scn = GetScenario();
            var trophy = scn.GetDSCard("trophy");
            var site = scn.GetLSStartingLocation();
            scn.StartGame();
            scn.MoveCardsToLocation(site, scn.GetDSCard("mara"));
            scn.AttachCardsTo(scn.GetDSCard("mara"), trophy);
            scn.SkipToDSTurn(Phase.CONTROL);
            scn.DSForceDrainAt(site);
            for (int i = 0; i < 6 && scn.GetDecidingPlayer().equals(scn.LS); i++)
                scn.LSPass();
            assertTrue(scn.DSCardActionAvailable(trophy, "Add 1 to Force drain"));
            if (add)
                scn.DSUseCardAction(trophy, "Add 1 to Force drain");
            scn.PassAllResponses();
            assertEquals(add ? 2 : 1, scn.GetForceDrainTotal());
        }
    }

    @Test
    public void TrophyOfAKillIsLostIfCharacterDisarmed() {
        var scn = GetScenario();
        var disarmed = scn.GetLSCard("disarmed");
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetDSCard("vader"), scn.GetDSCard("mara"), scn.GetLSCard("luke"));
        scn.AttachCardsTo(scn.GetDSCard("mara"), scn.GetDSCard("trophy"), scn.GetDSCard("saber"));
        scn.AttachCardsTo(scn.GetLSCard("luke"), scn.GetLSCard("blaster"));
        scn.MoveCardsToLSHand(disarmed);
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSPlayCard(disarmed);
        scn.PassAllResponses();
        scn.LSChooseCard(scn.GetDSCard("mara"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetDSCard("mara"), disarmed));
        assertInZone(Zone.LOST_PILE, scn.GetDSCard("trophy"), scn.GetDSCard("saber"));
    }

    private VirtualTableScenario versionScenario() {
        return new VirtualTableScenario(new HashMap<>() {{
            put("luke", "1_19");
        }}, new HashMap<>() {{
            put("trophy", "2273_11");
            put("current", "1273_11");
            put("cyborgCommander", "1271_1");
            put("generalGrievous", "203_27");
        }}, 10, 10, StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts, StartingSetup.NoLSShields,
                StartingSetup.NoDSShields, VirtualTableScenario.Open);
    }

    @Test
    public void OriginalTrophyOfAKillIsTheCurrentCardWithTheJune2011Text() {
        var s = versionScenario();
        assertVersion(s.GetDSCard("trophy").getBlueprint(), s.GetDSCard("current").getBlueprint(), "1273_11", "",
                LocalDate.of(2011, 6, 3), LocalDate.of(2013, 4, 27),
                "Deploy on Cyborg Commander, Galen, or your female of ability > 3. Character is immunity to attrition +2 (and power +2 if female). May add 1 to Force drain where present. This device lost if character Disarmed.");
    }

    private boolean mayDeployOn(String trophyKey, String grievousKey) {
        var s = versionScenario();
        var trophy = s.GetDSCard(trophyKey);
        var grievous = s.GetDSCard(grievousKey);
        s.StartGame();
        s.MoveCardsToLocation(s.GetDSStartingLocation(), grievous);
        s.MoveCardsToDSHand(trophy);
        s.SkipToDSTurn(Phase.DEPLOY);
        s.EnsureDSForcePile(10);
        boolean available = s.DSDeployAvailable(trophy);
        if (available) {
            s.DSDeployCard(trophy);
            if (s.DSHasCardChoiceAvailable(grievous)) s.DSChooseCard(grievous);
            s.PassAllResponses();
            assertEquals(grievous, trophy.getAttachedTo());
        }
        return available;
    }

    @Test
    public void OriginalTrophyOfAKillDeploysOnCyborgCommander() {
        assertTrue(mayDeployOn("trophy", "cyborgCommander"));
    }

    @Test
    public void OriginalTrophyOfAKillDoesNotDeployOnAnotherGrievous() {
        // Cyborg Commander is only the card printed with that title (Grievous, Hunter Of Jedi), not every Grievous
        assertFalse(mayDeployOn("trophy", "generalGrievous"));
        assertTrue(mayDeployOn("current", "generalGrievous"));
    }
}
