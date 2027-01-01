package com.gempukku.swccgo.cards.set112.light;

import com.gempukku.swccgo.common.CardType;
import com.gempukku.swccgo.common.Icon;
import com.gempukku.swccgo.common.Keyword;
import com.gempukku.swccgo.common.Phase;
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
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Underworld Contacts */
public class Card_112_010_Tests {
    private VirtualTableScenario GetScenario() {
        return new VirtualTableScenario(
                new HashMap<>() {{
                    put("card", "112_10"); // Underworld Contacts
                    put("cantina", "1_128"); // Tatooine: Cantina
                    put("han", "1_11"); // Han Solo
                    put("fixer", "1_30"); // Shistavanen Wolfman
                    put("fixer2", "1_30"); // Shistavanen Wolfman
                    put("arcona", "2_1"); // Arcona
                    put("bay", "1_129"); // Tatooine: Docking Bay 94
                }},
                new HashMap<>() {{
                    put("darkCantina", "1_290"); // Tatooine: Cantina
                    put("waters", "2_119"); // Dark Waters
                    put("control", "12_146"); // Control
                }},
                20, 20,
                StartingSetup.DefaultLSGroundLocation, StartingSetup.DSStartingLocation("1_295"),
                StartingSetup.NoLSStartingInterrupts, StartingSetup.NoDSStartingInterrupts,
                StartingSetup.NoLSShields, StartingSetup.NoDSShields,
                VirtualTableScenario.Open);
    }

    @Test
    public void UnderworldContactsStatsAndKeywordsAreCorrect() {
        var scn = GetScenario();
        var card = scn.GetLSCard("card").getBlueprint();

        assertEquals("Underworld Contacts", card.getTitle());
        assertEquals(Side.LIGHT, card.getSide());
        assertEquals(Uniqueness.UNIQUE, card.getUniqueness());
        assertEquals(4, card.getDestiny(), VirtualTableScenario.epsilon);
        scn.BlueprintCardTypeCheck(card, new ArrayList<>() {{
            add(CardType.EFFECT);
        }});
        scn.BlueprintIconCheck(card, new ArrayList<>() {{
            add(Icon.PREMIUM);
            add(Icon.EFFECT);
        }});
        scn.BlueprintKeywordCheck(card, new ArrayList<>() {{
            add(Keyword.DEPLOYS_ON_SITE);
        }});
    }

    @Test
    public void UnderworldContactsDeploysOnlyOnATatooineSite() {
        var scn = GetScenario();
        scn.StartGame();
        scn.MoveLocationToTable(scn.GetLSCard("cantina"));
        scn.MoveCardsToLSHand(scn.GetLSCard("card"));
        scn.SkipToLSTurn(Phase.DEPLOY);
        scn.LSDeployCard(scn.GetLSCard("card"));
        assertTrue(scn.LSHasCardChoicesAvailable(scn.GetDSStartingLocation(), scn.GetLSCard("cantina")));
        assertTrue(scn.LSHasCardChoiceNotAvailable(scn.GetLSStartingLocation()));
        scn.LSChooseCard(scn.GetLSCard("cantina"));
        scn.PassAllResponses();
        assertTrue(scn.IsAttachedTo(scn.GetLSCard("cantina"), scn.GetLSCard("card")));
    }

    private int GetForceActivated(boolean darkSide, boolean withEffect) {
        var scn = GetScenario();
        scn.StartGame();
        if (withEffect)
            scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        if (darkSide) {
            scn.SkipToLSTurn();
            scn.SkipToDSTurn(Phase.ACTIVATE);
            return scn.DSActivateMaxForceAndPass();
        }
        scn.SkipToLSTurn(Phase.ACTIVATE);
        return scn.LSActivateMaxForceAndPass();
    }

    @Test
    public void UnderworldContactsAddsOneToYourForceGenerationOnly() {
        assertEquals(GetForceActivated(false, false) + 1, GetForceActivated(false, true));
        assertEquals(GetForceActivated(true, false), GetForceActivated(true, true));
    }

    /** You Force drain at Mos Eisley, where Dark Waters is deployed, with these two characters. */
    private VirtualTableScenario GetDrainScenario(String first, String second, boolean withEffect) {
        var scn = GetScenario();
        var site = scn.GetDSStartingLocation();
        scn.StartGame();
        scn.MoveCardsToLocation(site, scn.GetLSCard(first), scn.GetLSCard(second));
        scn.AttachCardsTo(site, scn.GetDSCard("waters"));
        if (withEffect)
            scn.AttachCardsTo(site, scn.GetLSCard("card"));
        scn.MoveCardsToDSHand(scn.GetDSCard("control"));
        scn.SkipToLSTurn(Phase.CONTROL);
        scn.LSForceDrainAt(site);
        return scn;
    }

    private void AssertForceDrain(VirtualTableScenario scn, boolean isProtected) {
        scn.LSPass();
        boolean mayCancel = scn.DSAnyDecisionsAvailable() && scn.DSCardPlayAvailable(scn.GetDSCard("control"));
        scn.PassAllResponsesUntil("Force to lose");
        assertEquals(isProtected ? 2 : 2 - 1, scn.GetForceDrainTotal());
        assertEquals(!isProtected, mayCancel);
    }

    @Test
    public void UnderworldContactsKeepsOpponentFromCancelingOrModifyingForceDrainWhereYouHaveTwoDifferentAliens() {
        AssertForceDrain(GetDrainScenario("fixer", "arcona", true), true);
        AssertForceDrain(GetDrainScenario("fixer", "arcona", false), false);
    }

    @Test
    public void UnderworldContactsDoesNotProtectForceDrainWithTwoAliensOfTheSameTitle() {
        AssertForceDrain(GetDrainScenario("fixer", "fixer2", true), false);
    }

    @Test
    public void UnderworldContactsDoesNotProtectForceDrainWithAnAlienAndARebel() {
        AssertForceDrain(GetDrainScenario("fixer", "han", true), false);
    }

    @Test
    public void UnderworldContactsUsesTwoForceToRaiseYourConvertedTatooineSite() {
        var scn = GetScenario();
        var yours = scn.GetLSCard("cantina");
        scn.StartGame();
        scn.MoveLocationToTable(yours);
        scn.MoveCardsToDSHand(scn.GetDSCard("darkCantina"));
        scn.AttachCardsTo(scn.GetDSStartingLocation(), scn.GetLSCard("card"));
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(3);
        scn.DSPass();
        assertFalse(scn.LSCardActionAvailable(scn.GetLSCard("card"))); // no converted site
        scn.LSPass();
        scn.SkipToLSTurn();
        scn.SkipToDSTurn(Phase.DEPLOY);
        scn.EnsureLSForcePile(3);
        scn.DSDeployLocation(scn.GetDSCard("darkCantina"));
        assertInZone(Zone.CONVERTED_LOCATIONS, yours);
        int force = scn.GetLSForcePileCount();
        scn.PassAllResponses();
        scn.LSUseCardAction(scn.GetLSCard("card"));
        scn.LSChooseCard(scn.GetDSCard("darkCantina"));
        scn.PassAllResponses();
        assertInZone(Zone.LOCATIONS, yours);
        assertInZone(Zone.CONVERTED_LOCATIONS, scn.GetDSCard("darkCantina"));
        assertEquals(force - 2, scn.GetLSForcePileCount());
    }
}
