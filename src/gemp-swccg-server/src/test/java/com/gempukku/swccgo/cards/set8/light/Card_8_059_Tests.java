package com.gempukku.swccgo.cards.set8.light;

import com.gempukku.swccgo.common.CardSubtype;
import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Phase;
import com.gempukku.swccgo.common.Side;
import com.gempukku.swccgo.common.Uniqueness;
import com.gempukku.swccgo.common.Zone;
import com.gempukku.swccgo.framework.StartingSetup;
import com.gempukku.swccgo.framework.VirtualTableScenario;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashMap;

import static com.gempukku.swccgo.framework.Assertions.assertInHand;
import static com.gempukku.swccgo.framework.Assertions.assertInZone;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

/** Sound The Attack */
public class Card_8_059_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "8_59"); // Sound The Attack
                    put("glider", "8_82"); // Ewok Glider
                    put("spear", "8_89"); // Ewok Spear
                    put("rescue", "8_49"); // Ewok Rescue
                    put("sentry", "8_11"); // Ewok Sentry
                    put("blaster", "1_152"); // Blaster
                }},
                new HashMap<>() {{
                    put("vader", "1_168"); // Darth Vader
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DefaultDSGroundLocation,
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void SoundTheAttackStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Sound The Attack", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(5, card.getDestiny(), scn.epsilon);
        assertEquals(CardSubtype.USED_OR_LOST, card.getCardSubtype());
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.INTERRUPT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.ENDOR);
            add(Icon.INTERRUPT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>());
    }

    @Test
    public void SoundTheAttackTakesVehicleWeaponOrInterruptWithEwokInTitleIntoHandForOneForce() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.MoveCardsToTopOfOwnReserveDeck(scn.GetLSCard("glider"), scn.GetLSCard("spear"), scn.GetLSCard("rescue"), scn.GetLSCard("sentry"), scn.GetLSCard("blaster"));
        int force = scn.GetLSForcePileCount();
        scn.LSPlayCard(scn.GetLSCard("card"), "Take card into hand");
        scn.PassAllResponses();
        assertEquals(3, scn.LSGetSelectableCount());
        scn.LSChooseCard(scn.GetLSCard("spear"));
        scn.PassAllResponses();
        assertInHand(scn.GetLSCard("spear"));
        assertEquals(force - 1, scn.GetLSForcePileCount());
        assertInZone(Zone.TOP_OF_USED_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void SoundTheAttackAddsBattleDestinyWhenEwokIsDefendingBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("sentry"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSPass();
        int draws = scn.game().getModifiersQuerying().getNumBattleDestinyDraws(scn.gameState(), scn.LS, false, false);
        scn.LSPlayCard(scn.GetLSCard("card"), "Add one battle destiny");
        scn.PassAllResponses();
        assertEquals(draws + 1, scn.game().getModifiersQuerying().getNumBattleDestinyDraws(scn.gameState(), scn.LS, false, false));
        assertInZone(Zone.TOP_OF_LOST_PILE, scn.GetLSCard("card"));
    }

    @Test
    public void SoundTheAttackMayNotAddBattleDestinyWhenOwnerInitiatedBattle() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSCard("sentry"), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.BATTLE);
        scn.LSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card"), "Add one battle destiny"));
    }

    @Test
    public void SoundTheAttackMayNotAddBattleDestinyWhenOnlyNonEwoksAreDefending() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveCardsToLocation(scn.GetDSStartingLocation(), scn.GetLSFiller(1), scn.GetDSCard("vader"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToPhase(Phase.BATTLE);
        scn.DSStartBattleAndSkipToWeaponsSegment(scn.GetDSStartingLocation());
        scn.DSPass();
        assertFalse(scn.LSCardPlayAvailable(scn.GetLSCard("card"), "Add one battle destiny"));
    }
}
