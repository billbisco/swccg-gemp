package com.gempukku.swccgo.cards.set200.dark;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.ExpansionSet;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Force Field */
public class Card_200_119_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("luke", "1_19"); // Luke Skywalker
                    put("blaster", "1_152"); // Blaster
                    put("leia", "108_2"); // Leia With Blaster Rifle
                }},
                new HashMap<>() {{
                    put("card", "200_119"); // Force Field
                    put("vader", "1_168"); // Darth Vader
                    put("trooper", "1_194"); // Stormtrooper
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
    public void ForceFieldStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card").getBlueprint();

        assertEquals("Force Field", card.getTitle());
        assertEquals(Side.DARK, card.getSide());
        assertEquals(ExpansionSet.SET_0, card.getExpansionSet());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.INTERRUPT);
            add(Icon.VIRTUAL_SET_0);
            add(Icon.CLOUD_CITY);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<Keyword>());
    }

    @Test
    public void ForceFieldUsedCancelsCharacterWeaponTargetingCharacterOfAbilityAboveFour() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var vader = scn.GetDSCard("vader");

        FireAt(scn, "vader", false);
        scn.DSPlayUsedInterrupt(card);
        scn.PassAllResponses();
        assertFalse(vader.isHit());
        assertTrue(scn.GetDSUsedPile().contains(card));
    }

    @Test
    public void ForceFieldDoesNotCancelCharacterWeaponTargetingCharacterOfLowAbility() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var trooper = scn.GetDSCard("trooper");

        FireAt(scn, "trooper", false);
        assertFalse(scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(card));
        scn.PassAllResponses();
        assertTrue(trooper.isHit());
    }

    @Test
    public void ForceFieldLostCancelsPermanentWeaponTargetingYourCharacterForTwoForce() {
        var scn = GetScenario();
        var card = scn.GetDSCard("card");
        var trooper = scn.GetDSCard("trooper");

        FireAt(scn, "trooper", true);
        int force = scn.GetDSForcePileCount();
        scn.DSPlayLostInterrupt(card);
        scn.PassAllResponses();
        assertFalse(trooper.isHit());
        assertEquals(force - 2, scn.GetDSForcePileCount());
        assertTrue(scn.GetDSLostPile().contains(card));
    }

    private void FireAt(VirtualTableScenario scn, String target, boolean permanentWeapon) {
        var luke = scn.GetLSCard("luke");
        var leia = scn.GetLSCard("leia");
        var blaster = scn.GetLSCard("blaster");
        var lsSite = scn.GetLSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(lsSite, luke, leia, scn.GetDSCard("vader"), scn.GetDSCard("trooper"));
        scn.AttachCardsTo(luke, blaster);
        scn.MoveCardsToDSHand(scn.GetDSCard("card"));
        scn.EnsureLSForcePile(4);
        scn.EnsureDSForcePile(3);
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(lsSite);
        scn.PrepareLSDestiny(7);
        scn.LSUseCardAction(permanentWeapon ? leia : blaster, "Fire");
        scn.LSChooseCard(scn.GetDSCard(target));
        scn.PassForceUseResponses();
    }
}
