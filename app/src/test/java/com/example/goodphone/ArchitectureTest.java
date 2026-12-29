package com.example.goodphone;

import static com.tngtech.archunit.base.DescribedPredicate.not;
import static com.tngtech.archunit.core.domain.JavaCall.Predicates.target;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage;
import static com.tngtech.archunit.core.domain.properties.HasName.Predicates.nameMatching;
import static com.tngtech.archunit.core.domain.properties.HasOwner.Predicates.With.owner;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import android.app.Activity;
import android.util.Log;

import androidx.lifecycle.ViewModel;

import com.example.goodphone.ui.common.Dialogs;
import com.example.goodphone.ui.common.Navigator;
import com.example.goodphone.ui.common.SystemBarInsets;
import com.tngtech.archunit.core.domain.Dependency;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;

import org.junit.BeforeClass;
import org.junit.Test;

/** The rules of docs/ARCHITECTURE.md. When one fails, change the code or the document, not both. */
public class ArchitectureTest {
    private static final String APP = "com.example.goodphone";

    /** What Hilt and Dagger write into the packages of the classes they serve. */
    private static final String GENERATED =
            ".*(Hilt_|_Factory|_HiltModules|_GeneratedInjector|_MembersInjector|Dagger).*";

    private static JavaClasses app;

    @BeforeClass
    public static void readClasses() {
        app = new ClassFileImporter()
                .withImportOption(location -> !location.contains("UnitTest")
                        && !location.contains("/databinding/"))
                .importPackages(APP)
                .that(not(nameMatching(GENERATED)));
    }

    @Test
    public void screensDoNotKnowTheNetwork() {
        noClasses().that().resideInAPackage(APP + ".ui..")
                .should().dependOnClassesThat()
                .resideInAnyPackage(APP + ".data.api..", "retrofit2..", "okhttp3..",
                        "com.google.gson..")
                .check(app);
    }

    @Test
    public void dataDoesNotKnowTheScreens() {
        noClasses().that().resideInAnyPackage(APP + ".data..", APP + ".domain..")
                .should().dependOnClassesThat().resideInAPackage(APP + ".ui..")
                .check(app);
    }

    @Test
    public void modelsAreAtTheBottom() {
        noClasses().that().resideInAPackage(APP + ".data.model..")
                .should().dependOnClassesThat(resideInAPackage(APP + "..")
                        .and(not(resideInAPackage(APP + ".data.model.."))))
                .check(app);
    }

    @Test
    public void rulesRunWithoutAndroid() {
        noClasses().that().resideInAPackage(APP + ".domain..")
                .should().dependOnClassesThat(resideInAnyPackage("android..", "androidx..")
                        .and(not(resideInAPackage("androidx.annotation.."))))
                .check(app);
    }

    @Test
    public void viewModelsDoNotHoldViews() {
        noClasses().that().areAssignableTo(ViewModel.class)
                .should().dependOnClassesThat()
                .resideInAnyPackage("android.view..", "android.widget..", "android.app..",
                        APP + ".databinding..")
                .orShould().dependOnClassesThat().haveFullyQualifiedName("android.content.Context")
                .check(app);
    }

    @Test
    public void everyActivityHasAViewModel() {
        classes().that().areAssignableTo(Activity.class)
                .should(haveAViewModel())
                .check(app);
    }

    @Test
    public void adaptersOnlyShowWhatTheyAreGiven() {
        noClasses().that().haveSimpleNameEndingWith("Adapter")
                .should().dependOnClassesThat().resideInAPackage(APP + ".data.repo..")
                .orShould().dependOnClassesThat().areAssignableTo(ViewModel.class)
                .check(app);
    }

    /** The staff lists of orders and products build on the customer ones; nothing else is shared. */
    @Test
    public void featuresMeetInTheNavigatorOnly() {
        slices().matching(APP + ".ui.(*)..").should().notDependOnEachOther()
                .ignoreDependency(resideInAPackage(APP + ".ui.."),
                        resideInAPackage(APP + ".ui.common.."))
                .ignoreDependency(nameMatching(".*\\.Navigator.*"), resideInAPackage(APP + ".ui.."))
                .ignoreDependency(resideInAPackage(APP + ".ui.admin.."),
                        nameMatching(".*\\.(OrderListActivity|OrderListViewModel|OrderListViews"
                                + "|ProductListViewModel).*"))
                .check(app);
    }

    @Test
    public void onlyTheNavigatorStartsScreens() {
        noClasses().that().doNotBelongToAnyOf(Navigator.class)
                .should().callMethodWhere(target(nameMatching("startActivit(y|ies)")))
                .check(app);
    }

    /** Dialogs and SystemBarInsets look up android.R.id.content, which has no binding. */
    @Test
    public void viewsComeFromViewBinding() {
        noClasses().that().doNotBelongToAnyOf(Dialogs.class, SystemBarInsets.class)
                .should().callMethodWhere(target(nameMatching("findViewById|requireViewById")))
                .check(app);
    }

    @Test
    public void repositoriesAreInjected() {
        noClasses().should().callConstructorWhere(target(owner(
                        nameMatching(".*\\.data\\.repo\\.\\w+Repository"))))
                .check(app);
    }

    @Test
    public void everythingLogsThroughAppLog() {
        noClasses().that().resideOutsideOfPackage(APP + ".diagnostics..")
                .should().dependOnClassesThat().areAssignableTo(Log.class)
                .orShould().callMethod(Throwable.class, "printStackTrace")
                .check(app);
    }

    @Test
    public void imagesLoadThroughOneHelper() {
        noClasses().that().resideOutsideOfPackages(APP + ".ui.common..", APP + ".ui.admin..")
                .should().dependOnClassesThat().resideInAPackage("com.bumptech.glide..")
                .check(app);
    }

    private static ArchCondition<JavaClass> haveAViewModel() {
        return new ArchCondition<JavaClass>("have a ViewModel") {
            @Override
            public void check(JavaClass screen, ConditionEvents events) {
                for (Dependency dependency : screen.getDirectDependenciesFromSelf()) {
                    if (dependency.getTargetClass().isAssignableTo(ViewModel.class)) {
                        return;
                    }
                }
                events.add(SimpleConditionEvent.violated(screen,
                        screen.getName() + " has no ViewModel"));
            }
        };
    }
}
