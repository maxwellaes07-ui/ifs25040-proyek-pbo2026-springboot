import { injectGlobalWebcomponentCss } from 'Frontend/generated/jar-resources/theme-util.js';

import '@vaadin/vertical-layout/src/vaadin-vertical-layout.js';
import '@vaadin/app-layout/src/vaadin-app-layout.js';
import '@vaadin/horizontal-layout/src/vaadin-horizontal-layout.js';
import '@vaadin/button/src/vaadin-button.js';
import '@vaadin/tooltip/src/vaadin-tooltip.js';
import 'Frontend/generated/jar-resources/disableOnClickFunctions.js';
import '@vaadin/dialog/src/vaadin-dialog.js';
import '@vaadin/grid/src/vaadin-grid.js';
import '@vaadin/grid/src/vaadin-grid-column.js';
import '@vaadin/grid/src/vaadin-grid-sorter.js';
import '@vaadin/checkbox/src/vaadin-checkbox.js';
import 'Frontend/generated/jar-resources/flow-component-renderer.js';
import 'Frontend/generated/jar-resources/flow-component-directive.js';
import 'Frontend/generated/jar-resources/vaadin-grid/gridConnector.ts';
import 'Frontend/generated/jar-resources/vaadin-grid/vaadin-grid-flow-selection-column.ts';
import '@vaadin/grid/src/vaadin-grid-column-group.js';
import 'Frontend/generated/jar-resources/lit-renderer.ts';
import '@vaadin/context-menu/src/vaadin-context-menu.js';
import 'Frontend/generated/jar-resources/vaadin-context-menu/contextMenuConnector.ts';
import 'Frontend/generated/jar-resources/vaadin-context-menu/contextMenuTargetConnector.ts';
import '@vaadin/text-field/src/vaadin-text-field.js';
import '@vaadin/combo-box/src/vaadin-combo-box.js';
import 'Frontend/generated/jar-resources/vaadin-combo-box/comboBoxConnector.ts';
import '@vaadin/multi-select-combo-box/src/vaadin-multi-select-combo-box.js';
import '@vaadin/progress-bar/src/vaadin-progress-bar.js';
import '@vaadin/text-area/src/vaadin-text-area.js';
import '@vaadin/date-picker/src/vaadin-date-picker.js';
import 'Frontend/generated/jar-resources/vaadin-date-picker/datepickerConnector.ts';
import '@vaadin/integer-field/src/vaadin-integer-field.js';
import '@vaadin/upload/src/vaadin-upload.js';
import 'Frontend/generated/jar-resources/vaadin-upload/uploadManagerConnector.ts';
import '@vaadin/notification/src/vaadin-notification.js';
import '@vaadin/password-field/src/vaadin-password-field.js';
import '@vaadin/common-frontend/ConnectionIndicator.js';
import 'Frontend/generated/jar-resources/ReactRouterOutletElement.tsx';

const loadOnDemand = (key) => {
  const pending = [];
  if (key === '6323440b097ce36330b0fc94531b6563dfc0eb011235d0ca72d913f848f7e235') {
    pending.push(import('./chunks/chunk-5b4d88943030d38651fe6bdb92069307933d68abb434cdd2e11a23c7e321e0cc.js'));
  }
  if (key === '21405c13ec8ea26f14ab9cf501ca55b0f9419c45a1222a5c679da88f2a6b0efe') {
    pending.push(import('./chunks/chunk-5b4d88943030d38651fe6bdb92069307933d68abb434cdd2e11a23c7e321e0cc.js'));
  }
  if (key === 'a7b0486355876bcffe6193bebd1e9bdb55c4372f0e970fe8c9727afea4f76583') {
    pending.push(import('./chunks/chunk-5b4d88943030d38651fe6bdb92069307933d68abb434cdd2e11a23c7e321e0cc.js'));
  }
  if (key === 'bfd80e73daf41b67b06fb368e423f3a0e137d8600c7ffa81278cb220a2be665f') {
    pending.push(import('./chunks/chunk-881ce04476e377d40764589b408791ae372d1c8a01839a2d7553b57a3d241770.js'));
  }
  return Promise.all(pending);
}
window.Vaadin = window.Vaadin || {};
window.Vaadin.Flow = window.Vaadin.Flow || {};
window.Vaadin.Flow.loadOnDemand = loadOnDemand;
window.Vaadin.Flow.resetFocus = () => {
 let ae=document.activeElement;
 while(ae&&ae.shadowRoot) ae = ae.shadowRoot.activeElement;
 return !ae || ae.blur() || ae.focus() || true;
}